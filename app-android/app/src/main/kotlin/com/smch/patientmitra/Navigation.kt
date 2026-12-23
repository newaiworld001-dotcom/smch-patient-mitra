
package com.smch.patientmitra

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.smch.patientmitra.ui.main.MainScreen
import com.smch.patientmitra.ui.main.HospitalServiceScreen

@Composable
fun MainNavigation() {

    val backStack = rememberNavBackStack(Main)

    NavDisplay(
        backStack = backStack,
        onBack = {
            backStack.removeLastOrNull()
        },
        entryProvider = entryProvider {

            entry<Main> {
                MainScreen(
                    onItemClick = { navKey ->
                        backStack.add(navKey)
                    }
                )
            }

            entry<PatientRegistration> {
                HospitalServiceScreen(
                    title = "Patient Registration",
                    description = "Guidance for patient registration at Silchar Medical College & Hospital.",
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<OPDAppointment> {
                HospitalServiceScreen(
                    title = "OPD Counter & Appointment",
                    description = "Guidance about OPD counters and appointments.",
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<FindDoctors> {
                HospitalServiceScreen(
                    title = "Find Doctors",
                    description = "Find information about doctors and hospital departments.",
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<HospitalFees> {
                HospitalServiceScreen(
                    title = "Hospital Fees & Test Prices",
                    description = "Guidance about hospital fees and diagnostic test prices. Please confirm current rates with the hospital.",
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<MedicalReports> {
                HospitalServiceScreen(
                    title = "Medical Reports",
                    description = "Guidance about medical reports and report collection.",
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<HospitalInformation> {
                HospitalServiceScreen(
                    title = "Hospital Information",
                    description = "Information about hospital departments, facilities and services.",
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<HospitalNavigation> {
                HospitalServiceScreen(
                    title = "Hospital Navigation",
                    description = "Guidance for finding hospital departments and facilities.",
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}
