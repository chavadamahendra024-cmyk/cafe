package com.example.cafeapp.user.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.cafeapp.R
import com.example.cafeapp.databinding.ActivityOrderTrackingBinding
import com.example.cafeapp.model.Order
import com.example.cafeapp.utils.Constants
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore

class OrderTrackingActivity : AppCompatActivity(), OnMapReadyCallback {
    private lateinit var binding: ActivityOrderTrackingBinding
    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val db = FirebaseFirestore.getInstance()
    private var orderId: String? = null
    private var currentOrder: Order? = null

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderTrackingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        orderId = intent.getStringExtra(Constants.EXTRA_ORDER_ID)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.btnViewInGoogleMaps.setOnClickListener {
            openInGoogleMaps()
        }
        
        // btnCall is deleted as per request
    }

    private fun openInGoogleMaps() {
        currentOrder?.let { order ->
            if (order.latitude != null && order.longitude != null) {
                val gmmIntentUri = Uri.parse("google.navigation:q=${order.latitude},${order.longitude}")
                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                mapIntent.setPackage("com.google.android.apps.maps")
                if (mapIntent.resolveActivity(packageManager) != null) {
                    startActivity(mapIntent)
                } else {
                    Toast.makeText(this, "Google Maps app not found", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Location not available", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        checkLocationPermission()
    }

    private fun checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST_CODE)
        } else {
            mMap.isMyLocationEnabled = true
            if (orderId != null) {
                trackOrderLocation(orderId!!)
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    mMap.isMyLocationEnabled = true
                    if (orderId != null) {
                        trackOrderLocation(orderId!!)
                    }
                }
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun trackOrderLocation(orderId: String) {
        db.collection(Constants.ORDERS_COLLECTION).document(orderId)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Toast.makeText(this, "Error tracking order", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    currentOrder = snapshot.toObject(Order::class.java)
                    updateUI(currentOrder)
                }
            }
    }

    private fun updateUI(order: Order?) {
        if (order?.latitude != null && order.longitude != null) {
            val deliveryLocation = LatLng(order.latitude, order.longitude)
            mMap.clear()
            mMap.addMarker(MarkerOptions().position(deliveryLocation).title("Delivery Partner Location"))
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(deliveryLocation, 15f))

            binding.tvStatus.text = "Status: ${order.status}"
            binding.tvOrderId.text = "Order #${order.orderId?.takeLast(6)}"
        }
    }
}
