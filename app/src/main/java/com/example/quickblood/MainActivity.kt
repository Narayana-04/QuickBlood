package com.example.quickblood

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.*
import androidx.navigation.NavController
import androidx.compose.runtime.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.firestore.FirebaseFirestore
import android.Manifest
import android.content.pm.PackageManager
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.ui.tooling.preview.Preview
data class Donor(
    val name: String,
    val bloodGroup: String,
    val phone: String
)

val donorList = mutableListOf<Donor>()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuickBloodApp()
        }
    }
}

@Composable
fun QuickBloodApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            HomeScreen(navController)
        }

        composable("find") {
            FindDonorScreen()
        }

        composable("donor") {
            BecomeDonorScreen()
        }

        composable("emergency") {
            EmergencyScreen()
        }
    }
}

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("🩸 QuickBlood", fontSize = 32.sp)

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = { navController.navigate("find") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Find Donor")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { navController.navigate("donor") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Become Donor")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { navController.navigate("emergency") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Emergency Request 🚨")
        }
    }
}

@Composable
fun FindDonorScreen() {

    var searchBlood by remember { mutableStateOf("") }
    var donorList by remember { mutableStateOf(listOf<Donor>()) }

    val db = FirebaseFirestore.getInstance()
    val context = androidx.compose.ui.platform.LocalContext.current

    // 🔥 Load data from Firebase
    LaunchedEffect(Unit) {
        db.collection("donors")
            .get()
            .addOnSuccessListener { result ->

                val list = mutableListOf<Donor>()

                for (document in result) {
                    val donor = Donor(
                        name = document.getString("name") ?: "",
                        bloodGroup = document.getString("bloodGroup") ?: "",
                        phone = document.getString("phone") ?: ""
                    )
                    list.add(donor)
                }

                donorList = list
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("Find Donor 🩸", fontSize = 24.sp)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = searchBlood,
            onValueChange = { searchBlood = it },
            label = { Text("Enter Blood Group") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        val filteredList = donorList.filter {
            it.bloodGroup.contains(searchBlood, ignoreCase = true)
        }

        if (filteredList.isEmpty()) {
            Text("No donors found")
        } else {

            filteredList.forEach { donor ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {

                    Column(modifier = Modifier.padding(12.dp)) {

                        Text("Name: ${donor.name}")
                        Text("Blood: ${donor.bloodGroup}")
                        Text("Phone: ${donor.phone}")

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                val intent = android.content.Intent(android.content.Intent.ACTION_DIAL)
                                intent.data = android.net.Uri.parse("tel:${donor.phone}")
                                context.startActivity(intent)
                            }
                        ) {
                            Text("Call 📞")
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun BecomeDonorScreen() {

    var name by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val db = FirebaseFirestore.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text("Become a Donor 🩸", fontSize = 26.sp)

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Enter Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = bloodGroup,
            onValueChange = { bloodGroup = it },
            label = { Text("Blood Group") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (name.isNotEmpty() && bloodGroup.isNotEmpty() && phone.isNotEmpty()) {

                    val donor = hashMapOf(
                        "name" to name,
                        "bloodGroup" to bloodGroup,
                        "phone" to phone
                    )

                    db.collection("donors")
                        .add(donor)
                        .addOnSuccessListener {

                            message = "✅ Registration Completed"

                            name = ""
                            bloodGroup = ""
                            phone = ""
                        }
                        .addOnFailureListener {
                            message = "❌ Failed to save"
                        }

                } else {
                    message = "❌ Fill all fields"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Register")
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ✅ SUCCESS MESSAGE
        Text(
            text = message,
            color = MaterialTheme.colorScheme.primary
        )
    }
}


@Composable
fun EmergencyScreen() {

    var donorList by remember { mutableStateOf(listOf<Donor>()) }
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    // 🔥 LOAD DATA FROM FIREBASE (WITH DEBUG)
    LaunchedEffect(Unit) {
        db.collection("donors")
            .get()
            .addOnSuccessListener { result ->

                println("🔥 TOTAL DONORS: ${result.size()}")

                val list = mutableListOf<Donor>()

                for (document in result) {

                    println("🔥 DATA: ${document.data}")

                    val donor = Donor(
                        name = document.getString("name") ?: "",
                        bloodGroup = document.getString("bloodGroup") ?: "",
                        phone = document.getString("phone") ?: ""
                    )
                    list.add(donor)
                }

                donorList = list

                if (list.isEmpty()) {
                    Toast.makeText(context, "⚠ No donors in Firebase", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "✅ Donors loaded: ${list.size}", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(context, "❌ Firebase Error: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    var selectedLanguage by remember { mutableStateOf("English") }
    var bloodNeeded by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text("🚨 Emergency Request", fontSize = 24.sp)

        Spacer(modifier = Modifier.height(20.dp))

        // 🔴 BLOOD INPUT
        OutlinedTextField(
            value = bloodNeeded,
            onValueChange = { bloodNeeded = it },
            label = { Text("Enter Blood Group") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 🌐 LANGUAGE BUTTONS
        Row {
            listOf("English", "Kannada", "Hindi").forEach { lang ->

                Button(
                    onClick = { selectedLanguage = lang },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedLanguage == lang)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(lang)
                }

                Spacer(modifier = Modifier.width(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 📩 PREVIEW
        val previewMessage = when (selectedLanguage) {

            "Kannada" -> "ತುರ್ತು! $bloodNeeded ರಕ್ತ ತಕ್ಷಣ ಬೇಕಾಗಿದೆ."

            "Hindi" -> "तुरंत आवश्यकता! $bloodNeeded रक्त की जरूरत है।"

            else -> "Emergency! Need $bloodNeeded blood urgently."
        }

        Text("Preview Message:")
        Text(previewMessage)

        Spacer(modifier = Modifier.height(20.dp))

        // 🚨 SEND BUTTON
        Button(
            onClick = {

                if (donorList.isEmpty()) {
                    Toast.makeText(context, "❌ No donors available", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (bloodNeeded.isEmpty()) {
                    Toast.makeText(context, "⚠ Enter blood group", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                // 🔐 PERMISSION CHECK
                if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.SEND_SMS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    Toast.makeText(context, "⚠ Allow SMS permission in settings", Toast.LENGTH_LONG).show()
                    return@Button
                }

                val message = previewMessage

                try {
                    val smsManager = context.getSystemService(SmsManager::class.java)

                    donorList.forEachIndexed { index, donor ->
                        Handler(Looper.getMainLooper()).postDelayed({
                            smsManager.sendTextMessage(
                                donor.phone,
                                null,
                                message,
                                null,
                                null
                            )
                        }, index * 2000L)
                    }

                    Toast.makeText(context, "✅ SMS Sent to Donors", Toast.LENGTH_SHORT).show()

                    // ✅ CLEAR INPUT FIELD
                    bloodNeeded = ""

                } catch (e: Exception) {
                    Toast.makeText(context, "❌ Failed to send SMS", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send Emergency SMS 🚨")
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("🩸 QuickBlood", fontSize = 32.sp)

        Spacer(modifier = Modifier.height(40.dp))

        Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
            Text("Find Donor")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
            Text("Become Donor")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
            Text("Emergency Request 🚨")
        }
    }
}