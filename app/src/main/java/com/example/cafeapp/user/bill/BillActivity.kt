package com.example.cafeapp.user.bill

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cafeapp.databinding.ActivityBillBinding
import com.example.cafeapp.model.Order
import com.example.cafeapp.user.home.OrderTrackingActivity
import com.example.cafeapp.user.home.UserHomeActivity
import com.example.cafeapp.utils.Constants
import com.example.cafeapp.utils.ThemeHelper
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class BillActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBillBinding
    private val db = FirebaseFirestore.getInstance()
    private var currentOrder: Order? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityBillBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val orderId = intent.getStringExtra(Constants.EXTRA_ORDER_ID)
        if (orderId != null) {
            fetchOrderDetails(orderId)
        }

        binding.btnDownloadPdf.setOnClickListener {
            generatePdfAndPrint()
        }

        binding.btnTrackOrder.setOnClickListener {
            val intent = Intent(this, OrderTrackingActivity::class.java)
            intent.putExtra(Constants.EXTRA_ORDER_ID, orderId)
            startActivity(intent)
        }

        binding.btnDone.setOnClickListener {
            val intent = Intent(this, UserHomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun fetchOrderDetails(id: String) {
        db.collection(Constants.ORDERS_COLLECTION).document(id).addSnapshotListener { document, _ ->
            val order = document?.toObject(Order::class.java)
            if (order != null) {
                currentOrder = order
                displayBill(order)
            }
        }
    }

    private fun displayBill(order: Order) {
        binding.tvOrderId.text = "Order ID: #${order.orderId?.takeLast(8)}"
        
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val date = order.timestamp?.let { Date(it) } ?: Date()
        binding.tvDate.text = "Date: ${sdf.format(date)}"
        
        binding.tvBillTotal.text = "₹${String.format("%.2f", order.totalPrice)}"
        
        // Dynamic Payment Badge
        binding.tvBillPaymentType.text = if (order.paymentType == "Online") "PAID" else "COD"
        binding.tvBillPaymentType.setBackgroundColor(
            if (order.paymentType == "Online") 
                android.graphics.Color.parseColor("#4CAF50") 
            else 
                android.graphics.Color.parseColor("#FF9800")
        )

        if (order.status == Constants.STATUS_OUT_FOR_DELIVERY) {
            binding.btnTrackOrder.visibility = View.VISIBLE
        } else {
            binding.btnTrackOrder.visibility = View.GONE
        }

        val billAdapter = BillItemsAdapter(order.items ?: emptyList())
        binding.rvBillItems.layoutManager = LinearLayoutManager(this)
        binding.rvBillItems.adapter = billAdapter
    }

    private fun generatePdfAndPrint() {
        val view = binding.layoutBillContent
        
        // Ensure view is laid out
        if (view.width <= 0 || view.height <= 0) {
            Toast.makeText(this, "Receipt not ready", Toast.LENGTH_SHORT).show()
            return
        }

        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        view.draw(canvas)

        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(view.width, view.height, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        
        page.canvas.drawBitmap(bitmap, 0f, 0f, null)
        pdfDocument.finishPage(page)

        val fileName = "CafeReceipt_${currentOrder?.orderId?.takeLast(5)}.pdf"
        
        try {
            // 1. Save to Downloads
            val savedUri = saveToDownloads(pdfDocument, fileName)
            
            // 2. Trigger Printing
            doPrint(bitmap)
            
            // 3. Option to open in Drive or other PDF Viewers
            savedUri?.let { openPdf(it) }
            
            pdfDocument.close()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveToDownloads(pdfDocument: PdfDocument, fileName: String): Uri? {
        var uri: Uri? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let {
                contentResolver.openOutputStream(it)?.use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                }
            }
        } else {
            val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(directory, fileName)
            FileOutputStream(file).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            // For older versions, we need to provide a URI for the saved file
            uri = FileProvider.getUriForFile(this, "${packageName}.provider", file)
        }
        Toast.makeText(this, "Receipt saved to Downloads", Toast.LENGTH_SHORT).show()
        return uri
    }

    private fun openPdf(uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(uri, "application/pdf")
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        
        try {
            startActivity(intent)
        } catch (e: Exception) {
            // If no default PDF viewer, show chooser including Google Drive
            val chooser = Intent.createChooser(intent, "Open Receipt with")
            startActivity(chooser)
        }
    }

    private fun doPrint(bitmap: Bitmap) {
        val printManager = getSystemService(Context.PRINT_SERVICE) as PrintManager
        val printAdapter = object : android.print.PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: android.os.CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = android.print.PrintDocumentInfo.Builder("cafe_receipt.pdf")
                    .setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out android.print.PageRange>?,
                destination: android.os.ParcelFileDescriptor,
                cancellationSignal: android.os.CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val pdfDocument = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1).create()
                val page = pdfDocument.startPage(pageInfo)
                page.canvas.drawBitmap(bitmap, 0f, 0f, null)
                pdfDocument.finishPage(page)
                try {
                    pdfDocument.writeTo(FileOutputStream(destination.fileDescriptor))
                    callback.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    pdfDocument.close()
                }
            }
        }
        printManager.print("Cafe Receipt", printAdapter, null)
    }
}
