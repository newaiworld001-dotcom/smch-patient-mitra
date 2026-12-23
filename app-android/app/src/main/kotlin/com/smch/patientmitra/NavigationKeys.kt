
package com.smch.patientmitra

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Main : NavKey

@Serializable
data object PatientRegistration : NavKey

@Serializable
data object OPDAppointment : NavKey

@Serializable
data object FindDoctors : NavKey

@Serializable
data object HospitalFees : NavKey

@Serializable
data object MedicalReports : NavKey

@Serializable
data object HospitalInformation : NavKey

@Serializable
data object HospitalNavigation : NavKey
