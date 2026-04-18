package com.example.contactbook

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.contactbook.ui.theme.ContactbookTheme
import androidx.compose.ui.tooling.preview.Preview
class MainActivity : ComponentActivity() {

    private val callPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            makePhoneCall()
        } else {
            Toast.makeText(
                this,
                getString(R.string.toast_permission_denied),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ContactbookTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    ContactBookScreen(
                        modifier = Modifier.padding(innerPadding),
                        onMakeCall = { makePhoneCall() },
                        onSendEmail = { sendEmail() },
                        onShowMap = { showOfficeOnMap() },
                        onShareContact = { shareContact() }
                    )
                }
            }
        }
    }

    private fun makePhoneCall() {
        val hasTelephony = packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)

        if (!hasTelephony) {
            Toast.makeText(
                this,
                getString(R.string.toast_no_telephony),
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CALL_PHONE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
            return
        }

        val phoneNumber = getString(R.string.phone_number_raw)
        val callIntent = Intent(Intent.ACTION_CALL).apply {
            data = "tel:$phoneNumber".toUri()
        }

        try {
            startActivity(callIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                this,
                getString(R.string.toast_no_call_app),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun sendEmail() {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:".toUri()
            putExtra(Intent.EXTRA_EMAIL, arrayOf(getString(R.string.contact_email)))
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject))
        }

        try {
            startActivity(emailIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                this,
                getString(R.string.toast_no_email_app),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun showOfficeOnMap() {
        val officeLat = getString(R.string.office_lat).toDoubleOrNull() ?: 60.0237
        val officeLon = getString(R.string.office_lon).toDoubleOrNull() ?: 30.2289
        val officeLabel = getString(R.string.office_label)

        val mapUri = "geo:$officeLat,$officeLon?q=$officeLat,$officeLon($officeLabel)".toUri()
        val googleMapsUri = "https://maps.google.com/maps?q=$officeLat,$officeLon($officeLabel)".toUri()

        val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)

        try {
            startActivity(mapIntent)
        } catch (_: ActivityNotFoundException) {
            try {
                val webIntent = Intent(Intent.ACTION_VIEW, googleMapsUri)
                startActivity(webIntent)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(
                    this,
                    getString(R.string.toast_no_map_app),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun shareContact() {
        val shareText = getString(
            R.string.share_contact_text,
            getString(R.string.contact_phone),
            getString(R.string.contact_email)
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }

        val chooserIntent = Intent.createChooser(
            shareIntent,
            getString(R.string.chooser_share_title)
        )

        try {
            startActivity(chooserIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                this,
                getString(R.string.toast_no_share_app),
                Toast.LENGTH_LONG
            ).show()
        }
    }
}

@Composable
fun ContactBookScreen(
    modifier: Modifier = Modifier,
    onMakeCall: () -> Unit,
    onSendEmail: () -> Unit,
    onShowMap: () -> Unit,
    onShareContact: () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.title_contact_book),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            HorizontalDivider(
                modifier = Modifier
                    .width(60.dp)
                    .padding(bottom = 32.dp),
                thickness = 3.dp,
                color = MaterialTheme.colorScheme.primary
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = stringResource(R.string.title_contact_info),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Text(
                        text = stringResource(R.string.label_phone),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.contact_phone),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Text(
                        text = stringResource(R.string.label_email),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.contact_email),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Text(
                        text = stringResource(R.string.label_office_address),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.office_address),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onMakeCall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF121212)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.button_call),
                        fontSize = 16.sp
                    )
                }

                Button(
                    onClick = onSendEmail,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E1E1E)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.button_email),
                        fontSize = 16.sp
                    )
                }

                Button(
                    onClick = onShowMap,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2C2C2C)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.button_map),
                        fontSize = 16.sp
                    )
                }

                Button(
                    onClick = onShareContact,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF3700B3)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.button_share),
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
@Preview(
    name = "Contact Book Screen"
)
@Composable
fun PreviewContactBookScreenLight() {
    ContactbookTheme {
        ContactBookScreen(
            onMakeCall = {},
            onSendEmail = {},
            onShowMap = {},
            onShareContact = {}
        )
    }
}