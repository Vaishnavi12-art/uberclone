package com.example.uber

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uber.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UberTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    App()
                }
            }
        }
    }
}

/* ---------------- NAVIGATION ---------------- */

@Composable
fun App() {
    var screen by remember { mutableStateOf("login") }
    var user by remember { mutableStateOf("") }
    var pickup by remember { mutableStateOf("") }
    var drop by remember { mutableStateOf("") }
    var selectedRide by remember { mutableStateOf("") }

    when (screen) {
        "login" -> LoginScreen(
            onLogin = {
                user = it
                screen = "home"
            },
            onRegister = { screen = "register" }
        )
        "register" -> RegisterScreen(
            onRegister = {
                user = it
                screen = "home"
            },
            onBack = { screen = "login" }
        )
        "home" -> HomeScreen(
            username = user,
            onNext = { p, d ->
                pickup = p
                drop = d
                screen = "ride"
            },
            onLogout = { screen = "login" }
        )
        "ride" -> RideSelectionScreen(
            onSelect = {
                selectedRide = it
                screen = "details"
            },
            onBack = { screen = "home" }
        )
        "details" -> RideDetailScreen(
            ride = selectedRide,
            pickup = pickup,
            drop = drop,
            onNext = { screen = "payment" },
            onBack = { screen = "ride" }
        )
        "payment" -> PaymentScreen(
            onPay = { screen = "done" },
            onBack = { screen = "details" }
        )
        "done" -> ConfirmationScreen(
            onDone = { screen = "home" }
        )
    }
}

/* ---------------- COMPONENTS ---------------- */

@Composable
fun UberButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = UberGray400,
            disabledContentColor = UberWhite
        )
    ) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UberTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = UberGray600) },
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = UberGray900) } },
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        visualTransformation = visualTransformation,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = UberGray100,
            unfocusedContainerColor = UberGray100,
            disabledContainerColor = UberGray50,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = UberBlack
        ),
        shape = RoundedCornerShape(8.dp),
        singleLine = true
    )
}

/* ---------------- LOGIN ---------------- */

@Composable
fun LoginScreen(onLogin: (String) -> Unit, onRegister: () -> Unit) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            "Uber",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 40.dp)
        )
        
        Spacer(Modifier.height(48.dp))
        
        Text("Enter your credentials", fontSize = 24.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(24.dp))

        UberTextField(user, { user = it }, "Username", leadingIcon = Icons.Default.Person)
        UberTextField(
            pass, { pass = it }, "Password", 
            leadingIcon = Icons.Default.Lock,
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(Modifier.weight(1.0f))

        UberButton("Next", onClick = { onLogin(user) }, enabled = user.isNotEmpty() && pass.isNotEmpty())
        
        Spacer(Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Don't have an account? ", color = UberGray700)
            Text(
                "Register",
                color = UberBlue,
                modifier = Modifier.clickable { onRegister() },
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}

/* ---------------- REGISTER ---------------- */

@Composable
fun RegisterScreen(onRegister: (String) -> Unit, onBack: () -> Unit) {
    var user by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.padding(top = 20.dp)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = UberBlack)
        }
        
        Text(
            "Create account",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 20.dp)
        )

        Spacer(Modifier.height(30.dp))

        UberTextField(user, { user = it }, "Full Name", leadingIcon = Icons.Default.Person)
        UberTextField(mobile, { mobile = it }, "Mobile Number", leadingIcon = Icons.Default.Phone)
        UberTextField(
            pass, { pass = it }, "Password", 
            leadingIcon = Icons.Default.Lock,
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(Modifier.weight(1.0f))

        UberButton("Register", onClick = { onRegister(user) })
        Spacer(Modifier.height(20.dp))
    }
}

/* ---------------- HOME ---------------- */

@Composable
fun HomeScreen(
    username: String,
    onNext: (String, String) -> Unit,
    onLogout: () -> Unit
) {
    var pickup by remember { mutableStateOf("") }
    var drop by remember { mutableStateOf("") }

    Box(Modifier.fillMaxSize()) {
        // Placeholder for Map
        Box(Modifier.fillMaxSize().background(UberGray200)) {
            Icon(
                Icons.Default.LocationOn, 
                contentDescription = null, 
                modifier = Modifier.align(Alignment.Center).size(80.dp),
                tint = UberGray500
            )
        }

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .statusBarsPadding(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = UberWhite,
                shadowElevation = 4.dp,
                modifier = Modifier.size(40.dp).clickable { onLogout() }
            ) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", modifier = Modifier.padding(8.dp))
            }
        }

        // Bottom Sheet Style Content
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(UberWhite, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(24.dp)
                .navigationBarsPadding()
        ) {
            Text(
                "Nice to see you, $username",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = UberBlack
            )

            Spacer(Modifier.height(20.dp))

            // Search Bar Style
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UberGray50, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(UberGray500, CircleShape))
                    Spacer(Modifier.width(16.dp))
                    BasicTextField(
                        value = pickup,
                        onValueChange = { pickup = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 16.sp),
                        decorationBox = { innerTextField ->
                            if (pickup.isEmpty()) Text("Pickup location", color = UberGray500)
                            innerTextField()
                        }
                    )
                }
                HorizontalDivider(Modifier.padding(vertical = 12.dp, horizontal = 24.dp), color = UberGray200)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(UberBlack))
                    Spacer(Modifier.width(16.dp))
                    BasicTextField(
                        value = drop,
                        onValueChange = { drop = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                        decorationBox = { innerTextField ->
                            if (drop.isEmpty()) Text("Where to?", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = UberBlack)
                            innerTextField()
                        }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            UberButton("Request Ride", onClick = { onNext(pickup, drop) }, enabled = drop.isNotEmpty())
        }
    }
}

/* ---------------- RIDE SELECTION ---------------- */

data class RideOption(val name: String, val price: String, val icon: ImageVector, val time: String, val description: String)

@Composable
fun RideSelectionScreen(onSelect: (String) -> Unit, onBack: () -> Unit) {
    val rides = listOf(
        RideOption("UberGo", "₹150", Icons.Default.DirectionsCar, "4 mins", "Affordable, compact rides"),
        RideOption("Premier", "₹220", Icons.Default.DirectionsCar, "3 mins", "Comfortable sedans, top-rated drivers"),
        RideOption("Uber Auto", "₹80", Icons.Default.ElectricRickshaw, "2 mins", "Doorstep pickup, no haggling"),
        RideOption("Uber Moto", "₹45", Icons.Default.TwoWheeler, "1 min", "Affordable motorcycle rides")
    )

    Column(Modifier.fillMaxSize().background(UberWhite)) {
        Box(modifier = Modifier.padding(16.dp).statusBarsPadding()) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
        }

        Text(
            "Choose a ride",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(Modifier.height(16.dp))

        LazyColumn(Modifier.weight(1f)) {
            items(rides) { ride ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect("${ride.name} - ${ride.price}") }
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(UberGray50, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(ride.icon, contentDescription = null, modifier = Modifier.size(40.dp), tint = UberBlack)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(ride.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(14.dp), tint = UberGray600)
                            Text("4", fontSize = 12.sp, color = UberGray600)
                        }
                        Text(ride.time + " • " + ride.description, fontSize = 12.sp, color = UberGray600)
                    }
                    Text(ride.price, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp), thickness = 0.5.dp, color = UberGray100)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 16.dp,
            color = UberWhite
        ) {
            Column(Modifier.padding(24.dp).navigationBarsPadding()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 16.dp)) {
                    Icon(Icons.Default.CreditCard, contentDescription = null, tint = UberBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("Personal • Cash", fontWeight = FontWeight.Medium)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
                UberButton("Confirm ${rides[0].name}", onClick = { onSelect("${rides[0].name} - ${rides[0].price}") })
            }
        }
    }
}

/* ---------------- DETAILS ---------------- */

@Composable
fun RideDetailScreen(
    ride: String,
    pickup: String,
    drop: String,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(UberWhite).padding(24.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.statusBarsPadding()) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        
        Text("Trip Details", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = UberGray50),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, UberGray200)
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(UberGray500, CircleShape))
                    Spacer(Modifier.width(16.dp))
                    Text(if (pickup.isEmpty()) "Current Location" else pickup, fontSize = 16.sp, color = UberGray700)
                }
                Box(modifier = Modifier.padding(start = 3.5.dp).height(24.dp).width(1.dp).background(UberGray300))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(UberBlack))
                    Spacer(Modifier.width(16.dp))
                    Text(drop, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = UberBlack)
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        DetailRow("Selected Ride", ride)
        DetailRow("Estimated Time", "8 mins")
        DetailRow("Driver Rating", "4.8 ★")

        Spacer(Modifier.weight(1f))

        UberButton("Proceed to Payment", onClick = onNext)
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = UberGray600, fontSize = 16.sp)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = UberBlack)
    }
    HorizontalDivider(color = UberGray100)
}

/* ---------------- PAYMENT ---------------- */

@Composable
fun PaymentScreen(onPay: () -> Unit, onBack: () -> Unit) {
    var selectedMethod by remember { mutableStateOf("Personal • Cash") }

    Column(Modifier.fillMaxSize().background(UberWhite).padding(24.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.statusBarsPadding()) {
            Icon(Icons.Default.Close, contentDescription = "Close")
        }
        
        Text("Payment Options", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(32.dp))

        PaymentOptionItem("Personal • Cash", Icons.Default.Payments, selectedMethod == "Personal • Cash") { selectedMethod = "Personal • Cash" }
        PaymentOptionItem("Uber Gift Card", Icons.Default.CardGiftcard, selectedMethod == "Gift Card") { selectedMethod = "Gift Card" }
        PaymentOptionItem("Credit / Debit Card", Icons.Default.CreditCard, selectedMethod == "Credit / Debit Card") { selectedMethod = "Credit / Debit Card" }

        Spacer(Modifier.weight(1f))

        UberButton("Book Ride", onClick = onPay)
    }
}

@Composable
fun PaymentOptionItem(name: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = UberBlack)
        Spacer(Modifier.width(16.dp))
        Text(name, fontSize = 18.sp, modifier = Modifier.weight(1f), color = UberBlack)
        if (isSelected) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = UberSuccess)
        }
    }
    HorizontalDivider(color = UberGray100)
}

/* ---------------- CONFIRMATION ---------------- */

@Composable
fun ConfirmationScreen(onDone: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(UberWhite)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(120.dp),
            color = UberSuccess.copy(alpha = 0.1f),
            shape = CircleShape
        ) {
            Icon(
                Icons.Default.CheckCircle, 
                contentDescription = null, 
                modifier = Modifier.padding(24.dp).fillMaxSize(), 
                tint = UberSuccess
            )
        }
        
        Spacer(Modifier.height(32.dp))
        
        Text(
            "Your ride is on the way!", 
            style = MaterialTheme.typography.headlineMedium, 
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = UberBlack
        )
        
        Spacer(Modifier.height(16.dp))
        
        Text(
            "Your driver will arrive at your pickup location in 4 minutes.",
            color = UberGray700,
            textAlign = TextAlign.Center,
            fontSize = 16.sp
        )

        Spacer(Modifier.height(48.dp))

        UberButton("Back to Home", onClick = onDone)
    }
}
