package com.mobile.waxedscannerpoc

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.github.legend295.fingerprintscanner.BuildConfig
import com.scanner.activity.FingerprintScanner
import com.scanner.utils.builder.ThemeOptions
import com.scanner.utils.constants.ScannerConstants
import com.scanner.utils.enums.ScanningType
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FingerprintScreen() {

    val context = LocalContext.current
    val activity = context as Activity
    val scope = rememberCoroutineScope()
    var status by remember {
        mutableStateOf("")
    }

    var scanningType by remember {
        mutableStateOf<ScanningType?>(null)
    }

    val themeOptions = remember {
        ThemeOptions().apply {
            buttonColor = R.color.black
            buttonTextColor = R.color.white
            messageColor = R.color.black
            titleTextColor = R.color.black
            contentTextColor = R.color.black
            buttonBackground = com.github.legend295.fingerprintscanner.R.drawable.bg_round_white
            popUpBackground = com.github.legend295.fingerprintscanner.R.drawable.bg_round_white
        }
    }

    val launcher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) {

            if (it.resultCode == Activity.RESULT_OK) {

                val list: ArrayList<File>? =
                    it.data?.serializable(ScannerConstants.DATA)

                val isVerified =
                    it.data?.getBooleanExtra(
                        ScannerConstants.VERIFICATION_RESULT,
                        false
                    )

                status =
                    if (list.isNullOrEmpty()) {
                        "Fingerprint verification :- $isVerified"
                    } else {
                        buildString {
                            append("File saved to paths :- ")
                            list.forEach {
                                append("\n${it.path}")
                            }
                        }
                    }
            }
        }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Button(
                onClick = {
                    scanningType = ScanningType.REGISTRATION
                }
            ) {
                Text("Registration")
            }

            Button(
                onClick = {
                    scanningType = ScanningType.VERIFICATION
                }
            ) {
                Text("Verification")
            }

            Text(
                text = status
            )
        }

        if (scanningType != null) {

            ScannerBottomSheet(
                type = scanningType!!,
                onDismiss = {
                    scanningType = null
                },
                onSubmit = { bvn, phone, name, amount, key ->

                    val currentType = scanningType
                    scanningType = null

                    when (currentType) {

                        ScanningType.REGISTRATION -> {
                            scope.launch {
                                FingerprintScanner.Builder(context)
                                    .setUniqueId(bvn)
                                    .setPhoneNumber(phone)
                                    .setScanningType(ScanningType.REGISTRATION)
                                    .setKey(key)
                                    .setThemeOptions(themeOptions)
                                    .setCustomData(
                                        JSONObject().apply {
                                            put("pin", 1234)
                                        }
                                    )
                                    .newRelicToken(BuildConfig.NEW_RELIC_TOKEN)
                                    .skipLocation(false)
                                    .start(activity, launcher) 
                            }

                        }

                        ScanningType.VERIFICATION -> {

                            FingerprintScanner.Builder(context)
                                .setUniqueId(bvn)
                                .setAmount(amount.toInt())
                                .setScanningType(ScanningType.VERIFICATION)
                                .newRelicToken(BuildConfig.NEW_RELIC_TOKEN)
                                .skipLocation(false)
                                .setThemeOptions(themeOptions)
                                .setKey(key)
                                .start(activity, launcher)
                        }

                        else -> Unit
                    }
                }
            )
        }
    }
}