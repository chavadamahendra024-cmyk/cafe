package com.example.cafeapp.utils

import com.example.cafeapp.model.Item
import com.example.cafeapp.model.Offer
import com.google.firebase.firestore.FirebaseFirestore

object DefaultData {
    private val db = FirebaseFirestore.getInstance()

    fun addDefaultItems() {
        val items = listOf(
            // Breakfast - All Veg
            Item("b1", "Masala Dosa", 120.0, "Crispy rice crepe with spiced potato filling.", "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=500", "Breakfast"),
            Item("b2", "Poha", 60.0, "Flattened rice tempered with spices and peanuts.", "https://images.unsplash.com/photo-1601050638911-c30206efac71?w=500", "Breakfast"),
            Item("b3", "Idli Sambhar", 80.0, "Steamed rice cakes served with lentil soup.", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500", "Breakfast"),
            Item("b4", "Aloo Paratha", 90.0, "Flatbread stuffed with spiced mashed potatoes.", "https://images.unsplash.com/photo-1601050638911-c30206efac71?w=500", "Breakfast"),
            Item("b5", "Veggie Sandwich", 100.0, "Grilled sandwich with fresh vegetables.", "https://images.unsplash.com/photo-1550507992-eb63efe57c41?w=500", "Breakfast"),

            // Lunch - All Veg
            Item("l1", "Paneer Butter Masala", 250.0, "Cottage cheese in rich tomato gravy.", "https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=500", "Lunch"),
            Item("l2", "Veg Dum Biryani", 220.0, "Fragrant basmati rice with spiced vegetables.", "https://images.unsplash.com/photo-1563379091339-03b11ea60b8b?w=500", "Lunch"),
            Item("l3", "Dal Makhani", 210.0, "Slow-cooked black lentils in creamy sauce.", "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500", "Lunch"),
            Item("l4", "Veg Thali", 180.0, "Complete Indian meal with roti, dal, and veg.", "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500", "Lunch"),
            Item("l5", "Butter Naan", 40.0, "Soft and buttery leavened flatbread.", "https://images.unsplash.com/photo-1585934189702-7c89955f37e2?w=500", "Lunch"),

            // Drinks - All Veg
            Item("d1", "Masala Chai", 30.0, "Spiced Indian milk tea.", "https://images.unsplash.com/photo-1561336313-0bd5e0b27ec8?w=500", "Drinks"),
            Item("d2", "Cold Coffee", 150.0, "Blended coffee with milk and ice cream.", "https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=500", "Drinks"),
            Item("d3", "Mango Lassi", 120.0, "Creamy yogurt drink with mango pulp.", "https://images.unsplash.com/photo-1541658016709-82737e58dbec?w=500", "Drinks"),
            Item("d4", "Fresh Lime Soda", 60.0, "Refreshing lemon drink with soda.", "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=500", "Drinks"),
            Item("d5", "Hot Chocolate", 180.0, "Rich and creamy melted chocolate.", "https://images.unsplash.com/photo-1544787210-22bb840c4d21?w=500", "Drinks"),

            // Dinner - All Veg
            Item("dn1", "Kadhai Paneer", 260.0, "Paneer cooked with bell peppers and spices.", "https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=500", "Dinner"),
            Item("dn2", "Malai Kofta", 240.0, "Vegetable dumplings in rich creamy gravy.", "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=500", "Dinner"),
            Item("dn3", "Mixed Veg", 190.0, "Assorted seasonal vegetables sauteed with spices.", "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=500", "Dinner"),
            Item("dn4", "Garlic Naan", 50.0, "Leavened flatbread flavored with garlic.", "https://images.unsplash.com/photo-1585934189702-7c89955f37e2?w=500", "Dinner"),
            Item("dn5", "Mushroom Masala", 230.0, "Fresh mushrooms cooked in spiced tomato gravy.", "https://images.unsplash.com/photo-1603894584714-f48293bd442d?w=500", "Dinner")
        )

        // Clear and add new veg items
        db.collection(Constants.ITEMS_COLLECTION).get().addOnSuccessListener { querySnapshot ->
            for (document in querySnapshot.documents) {
                document.reference.delete()
            }
            for (item in items) {
                db.collection(Constants.ITEMS_COLLECTION).document(item.id!!).set(item)
            }
            addDefaultOffers() // Initialize offers after items
        }
    }

    private fun addDefaultOffers() {
        val offers = listOf(
            Offer("offer1", "30% OFF - Masala Dosa", "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=500", "Special Deal!", null, 30, false, listOf("b1")),
            Offer("offer2", "30% OFF - Paneer Special", "https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=500", "Tasty Paneer!", null, 30, false, listOf("l1")),
            Offer("offer3", "30% OFF - Veg Biryani", "https://images.unsplash.com/photo-1563379091339-03b11ea60b8b?w=500", "Fragrant Biryani!", null, 30, false, listOf("l2")),
            Offer("offer4", "30% OFF - Mango Lassi", "https://images.unsplash.com/photo-1541658016709-82737e58dbec?w=500", "Refreshing!", null, 30, false, listOf("d3")),
            Offer("offer5", "30% OFF - Dal Makhani", "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500", "Creamy Goodness!", null, 30, false, listOf("l3"))
        )

        db.collection("offers").get().addOnSuccessListener { querySnapshot ->
            for (document in querySnapshot.documents) {
                document.reference.delete()
            }
            for (offer in offers) {
                db.collection("offers").document(offer.id!!).set(offer)
            }
        }
    }
}
