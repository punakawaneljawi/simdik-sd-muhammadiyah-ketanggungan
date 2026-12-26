package id.sch.muhammadiyahketanggungan.simdik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val Forest = Color(0xFF087A50)
private val Ink = Color(0xFF17324D)
private val PaleGreen = Color(0xFFE9F5EC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureFirebase()
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF7F9F7)
                ) {
                    SimdikApp()
                }
            }
        }
    }

    private fun configureFirebase() {
        if (BuildConfig.FIREBASE_API_KEY.isBlank() ||
            BuildConfig.FIREBASE_APP_ID.isBlank() ||
            BuildConfig.FIREBASE_PROJECT_ID.isBlank() ||
            BuildConfig.FIREBASE_SENDER_ID.isBlank()
        ) return

        val options = FirebaseOptions.Builder()
            .setApiKey(BuildConfig.FIREBASE_API_KEY)
            .setApplicationId(BuildConfig.FIREBASE_APP_ID)
            .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
            .setGcmSenderId(BuildConfig.FIREBASE_SENDER_ID)
            .build()
        FirebaseApp.initializeApp(this, options)
    }
}

private data class Module(val title: String, val collection: String, val icon: String)
private data class SchoolValue(val title: String, val detail: String)

private val modules = listOf(
    Module("Siswa", "students", "👧"),
    Module("Guru", "teachers", "👩‍🏫"),
    Module("Kelas", "classes", "🏫"),
    Module("Jadwal", "schedules", "🗓️"),
    Module("Presensi", "attendance", "✅"),
    Module("Nilai", "grades", "📚"),
    Module("Pengumuman", "announcements", "📣")
)

private val values = listOf(
    SchoolValue("Inklusif", "Menghargai perbedaan dan saling membantu."),
    SchoolValue("Karakter Islami", "Beriman, bertakwa, dan berakhlak mulia."),
    SchoolValue("Disiplin", "Taat aturan, tepat waktu, dan bertanggung jawab."),
    SchoolValue("Kejujuran", "Berkata dan bertindak jujur, dapat dipercaya."),
    SchoolValue("Kemandirian", "Percaya diri dan tekun menyelesaikan tugas."),
    SchoolValue("Musyawarah", "Mendengarkan dan mengambil keputusan bersama."),
    SchoolValue("Literasi Digital", "Bijak memanfaatkan teknologi untuk belajar.")
)

private val demoRecords = mapOf(
    "students" to listOf("Alya Putri · Kelas 4A", "Bima Pratama · Kelas 4A"),
    "teachers" to listOf("Ibu Siti Rahma · Wali Kelas 4A", "Pak Ahmad Fauzi · Pendidikan Agama"),
    "classes" to listOf("Kelas 4A · 28 siswa", "Kelas 4B · 27 siswa"),
    "schedules" to listOf("07.00 · Matematika · Kelas 4A", "09.30 · Bahasa Indonesia · Kelas 4A"),
    "attendance" to listOf("Alya Putri · Hadir", "Bima Pratama · Hadir"),
    "grades" to listOf("Alya Putri · Matematika · 88", "Bima Pratama · Bahasa Indonesia · 91"),
    "announcements" to listOf("Selamat datang di SIMDIK SD Muhammadiyah Ketanggungan.")
)

@Composable
private fun SimdikApp() {
    val context = LocalContext.current
    val configured = remember {
        FirebaseApp.getApps(context).isNotEmpty()
    }
    var signedIn by remember { mutableStateOf(configured && FirebaseAuth.getInstance().currentUser != null) }
    var demoMode by remember { mutableStateOf(!configured) }
    var selectedModule by remember { mutableStateOf<Module?>(null) }

    when {
        !signedIn && !demoMode -> LoginScreen(onSignedIn = { signedIn = true })
        selectedModule != null -> ModuleScreen(
            module = selectedModule!!,
            demoMode = demoMode,
            onBack = { selectedModule = null }
        )
        else -> HomeScreen(
            demoMode = demoMode,
            onOpenModule = { selectedModule = it },
            onSignOut = {
                if (configured) FirebaseAuth.getInstance().signOut()
                demoMode = !configured
                signedIn = false
            }
        )
    }
}

@Composable
private fun LoginScreen(onSignedIn: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("SIMDIK", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Forest)
        Text("SD Muhammadiyah Ketanggungan", color = Ink)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            password,
            { password = it },
            label = { Text("Kata sandi") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        if (error.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    error = "Email dan kata sandi wajib diisi."
                } else {
                    loading = true
                    FirebaseAuth.getInstance().signInWithEmailAndPassword(email.trim(), password)
                        .addOnCompleteListener { result ->
                            loading = false
                            if (result.isSuccessful) onSignedIn()
                            else error = result.exception?.localizedMessage ?: "Login gagal."
                        }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) { Text(if (loading) "Memeriksa..." else "Masuk") }
    }
}

@Composable
private fun HomeScreen(
    demoMode: Boolean,
    onOpenModule: (Module) -> Unit,
    onSignOut: () -> Unit
) {
    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("SIMDIK", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Forest)
                        Text("SD Muhammadiyah Ketanggungan", color = Ink)
                    }
                    TextButton(onClick = onSignOut) { Text(if (demoMode) "Keluar demo" else "Keluar") }
                }
            }
            if (demoMode) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = PaleGreen)) {
                        Text(
                            "Mode demo — siapkan konfigurasi Firebase untuk mengaktifkan login dan data sekolah.",
                            modifier = Modifier.padding(14.dp),
                            color = Ink
                        )
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Selamat datang 👋", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Bersama tumbuh, bersama berprestasi, bersama berakhlak mulia.", color = Color.White)
                    }
                }
            }
            item { Text("Layanan sekolah", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink) }
            items(modules) { module ->
                Card(
                    onClick = { onOpenModule(module) },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(module.icon, style = MaterialTheme.typography.headlineSmall)
                        Column(Modifier.weight(1f).padding(start = 14.dp)) {
                            Text(module.title, fontWeight = FontWeight.SemiBold, color = Ink)
                            Text(if (demoMode) "Contoh informasi ${module.title.lowercase()}" else "Buka data ${module.title.lowercase()}", color = Color.Gray)
                        }
                        Text("›", style = MaterialTheme.typography.headlineMedium, color = Forest)
                    }
                }
            }
            item { Text("Core values sekolah", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink) }
            items(values) { value ->
                Card(colors = CardDefaults.cardColors(containerColor = PaleGreen)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(value.title, fontWeight = FontWeight.Bold, color = Forest)
                        Text(value.detail, color = Ink)
                    }
                }
            }
            item {
                Text(
                    "Jl. Raya Ketanggungan, Kab. Brebes",
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun ModuleScreen(module: Module, demoMode: Boolean, onBack: () -> Unit) {
    var records by remember(module, demoMode) { mutableStateOf<List<String>?>(null) }
    var error by remember(module, demoMode) { mutableStateOf("") }

    LaunchedEffect(module, demoMode) {
        if (!demoMode) {
            FirebaseFirestore.getInstance().collection(module.collection).get()
                .addOnSuccessListener { snapshot ->
                    records = snapshot.documents.map { document ->
                        document.getString("name")
                            ?: document.getString("title")
                            ?: document.getString("date")
                            ?: document.id
                    }
                }
                .addOnFailureListener { exception -> error = exception.localizedMessage ?: "Data gagal dimuat." }
        }
    }

    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedButton(onClick = onBack) { Text("← Kembali") }
                Spacer(Modifier.height(12.dp))
                Text(
                    "${module.icon} ${module.title}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Forest
                )
                Text(
                    if (demoMode) "Pratinjau data SIMDIK" else "Data dari Firebase · ${module.collection}",
                    color = Color.Gray
                )
                Spacer(Modifier.height(8.dp))
            }
            when {
                demoMode -> items(demoRecords[module.collection].orEmpty()) { record ->
                    Card(colors = CardDefaults.cardColors(containerColor = PaleGreen)) {
                        Text(record, Modifier.fillMaxWidth().padding(16.dp), color = Ink)
                    }
                }
                error.isNotBlank() -> item { Text(error, color = MaterialTheme.colorScheme.error) }
                records == null -> item { Text("Memuat data...") }
                records!!.isEmpty() -> item { Text("Belum ada data ${module.title.lowercase()}.") }
                else -> items(records!!) { record ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Text(record, Modifier.fillMaxWidth().padding(16.dp), color = Ink)
                    }
                }
            }
        }
    }
}
