package com.example.nammavastra

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nammavastra.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore

// 1. Data Model
data class SareeDesign(val name: String, val imageRes: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(modifier = Modifier.fillMaxSize(), color = Beige) {
                NammaVastraMain()
            }
        }
    }
}

@Composable
fun NammaVastraMain() {
    var screen by remember { mutableStateOf("Gallery") }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(Maroon).padding(16.dp)) {
            Text("NAMMA VASTRA", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(8.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            val buttons = listOf("Loom" to "Gallery", "Trends" to "Trends", "Price" to "Calc", "Story" to "Story")
            buttons.forEach { (label, screenId) ->
                Button(
                    onClick = { screen = screenId },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (screen == screenId) Indigo else Maroon)
                ) {
                    Text(label)
                }
            }
        }

        when (screen) {
            "Gallery" -> LoomGallery()
            "Trends" -> TrendBoardScreen()
            "Calc" -> PriceCalculatorScreen()
            "Story" -> WeaverStoryScreen()
        }
    }
}

@Composable
fun LoomGallery() {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val sarees = remember { mutableStateListOf<SareeDesign>() }
    var showDialog by remember { mutableStateOf(false) }
    var newIdeaName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        db.collection("sarees").addSnapshotListener { snapshots, _ ->
            if (snapshots != null) {
                sarees.clear()
                for (doc in snapshots.documents) {
                    val cloudName = doc.getString("name") ?: "Saree Design"

                    // --- SMART IMAGE LOGIC FOR YOUR 10 PICS ---
                    val imageToShow = when {
                        // Molakalmuru Combinations
                        cloudName.contains("Molakalmuru", true) && cloudName.contains("Wedding", true) -> R.drawable.molakalmuru_wedding
                        cloudName.contains("Molakalmuru", true) && cloudName.contains("Reception", true) -> R.drawable.molakalmuru_receptions
                        cloudName.contains("Molakalmuru", true) && cloudName.contains("Religious", true) -> R.drawable.molakalmuru_religious
                        cloudName.contains("Molakalmuru", true) && cloudName.contains("Cream", true) -> R.drawable.molakalmuru_cream
                        cloudName.contains("Molakalmuru", true) && cloudName.contains("Green", true) -> R.drawable.molakalmuru_green

                        // Ilkal Combinations
                        cloudName.contains("Ilkal", true) && cloudName.contains("Blue", true) -> R.drawable.ilkal_blue
                        cloudName.contains("Ilkal", true) && cloudName.contains("Red", true) -> R.drawable.ilkal_red
                        cloudName.contains("Ilkal", true) && cloudName.contains("Green", true) -> R.drawable.ilkal_green
                        cloudName.contains("Ilkal", true) && cloudName.contains("Pink", true) -> R.drawable.ilkal_pink

                        // Fallbacks
                        cloudName.contains("Molakalmuru", true) -> R.drawable.molakalmuru_saree
                        else -> R.drawable.ilkal_saree
                    }
                    sarees.add(SareeDesign(cloudName, imageToShow))
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(sarees) { saree ->
                Card(modifier = Modifier.padding(12.dp).fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column {
                        Image(
                            painter = painterResource(id = saree.imageRes),
                            contentDescription = null,
                            modifier = Modifier.height(220.dp).fillMaxWidth(),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(saree.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Maroon)
                            Text("Traditional Handloom Excellence", color = Color.Gray)
                            Button(
                                onClick = {
                                    val url = "https://wa.me/917975640090?text=${Uri.encode("Inquiry: ${saree.name}")}"
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                },
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Green)
                            ) {
                                Text("WhatsApp Inquiry", color = White)
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = Green,
            contentColor = White
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add")
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Upload New Design", color = Maroon) },
            text = {
                OutlinedTextField(
                    value = newIdeaName,
                    onValueChange = { newIdeaName = it },
                    label = { Text("e.g. Red Ilkal Kasuti") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newIdeaName.isNotEmpty()) {
                        db.collection("sarees").add(hashMapOf("name" to newIdeaName))
                        showDialog = false
                        newIdeaName = ""
                    }
                }) { Text("Upload") }
            }
        )
    }
}

@Composable
fun TrendBoardScreen() {
    val trends = listOf(
        Pair("City Pastels", "Bangalore boutiques want Mint and Peach tones."),
        Pair("Earth Collection", "Natural brown and terracotta are trending.")
    )
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item { Text("Fashion Trends", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Maroon) }
        items(trends) { trend ->
            Card(modifier = Modifier.padding(top = 16.dp).fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(trend.first, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Indigo)
                    Text(trend.second, color = Color.DarkGray)
                    Row(modifier = Modifier.padding(top = 8.dp)) {
                        Box(Modifier.size(30.dp).background(Color(0xFFB2EBF2), RoundedCornerShape(15.dp)))
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.size(30.dp).background(Color(0xFFFFCCBC), RoundedCornerShape(15.dp)))
                    }
                }
            }
        }
    }
}

@Composable
fun PriceCalculatorScreen() {
    var mat by remember { mutableStateOf("") }
    var lab by remember { mutableStateOf("") }
    var result by remember { mutableStateOf(0.0) }
    Column(modifier = Modifier.padding(16.dp).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Fair Price Tool", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Maroon)
        OutlinedTextField(value = mat, onValueChange = { mat = it }, label = { Text("Material Cost") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = lab, onValueChange = { lab = it }, label = { Text("Labor Cost") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { result = ((mat.toDoubleOrNull() ?: 0.0) + (lab.toDoubleOrNull() ?: 0.0)) * 2.5 }, modifier = Modifier.padding(10.dp)) {
            Text("Calculate Price")
        }
        if (result > 0) {
            Card(modifier = Modifier.padding(top = 20.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Gold)) {
                Text("Retail Price: ₹${result.toInt()}", modifier = Modifier.padding(20.dp), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Maroon)
            }
        }
    }
}

@Composable
fun WeaverStoryScreen() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Our Heritage", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Maroon)
        Text("Ilkal and Molakalmuru weaving dates back centuries. The Tope Teni technique and nature-inspired buttas are the pride of Karnataka.", color = Color.DarkGray)
    }
}