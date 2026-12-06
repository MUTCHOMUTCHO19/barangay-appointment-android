package com.example.barangay_appointment_system


import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.barangay_appointment_system.data.local.DatabaseProvider
import com.example.barangay_appointment_system.data.repository.AppointmentRepository
import com.example.barangay_appointment_system.data.repository.NotificationRepository
import com.example.barangay_appointment_system.data.repository.ScheduleRepository
import com.example.barangay_appointment_system.data.repository.ServiceRepository
import com.example.barangay_appointment_system.data.repository.UserRepository
import com.example.barangay_appointment_system.ui.theme.Barangay_Appointment_SystemTheme
import com.example.barangay_appointment_system.viewmodel.AppointmentsViewModel
import com.example.barangay_appointment_system.viewmodel.AppointmentsViewModelFactory
import com.example.barangay_appointment_system.viewmodel.NotificationsViewModel
import com.example.barangay_appointment_system.viewmodel.NotificationsViewModelFactory
import com.example.barangay_appointment_system.viewmodel.SchedulesViewModel
import com.example.barangay_appointment_system.viewmodel.SchedulesViewModelFactory
import com.example.barangay_appointment_system.viewmodel.ServicesViewModel
import com.example.barangay_appointment_system.viewmodel.ServicesViewModelFactory
import com.example.barangay_appointment_system.viewmodel.UsersViewModel
import com.example.barangay_appointment_system.viewmodel.UsersViewModelFactory
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.derivedStateOf
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.navigation.NavType
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import retrofit2.http.Query
import java.util.concurrent.TimeUnit


// PRIMARY COLORS
val NavyBlue = Color(0xFF12345A)
val DarkNavy = Color(0xFF0B2340)
val Teal = Color(0xFF009688)
val LightTeal = Color(0xFFB2DFDB)

// BACKGROUND COLORS
val ScreenBackground = Color(0xFFF3F6FA)
val CardWhite = Color(0xFFFFFFFF)

// TEXT COLORS
val PrimaryText = Color(0xFF263238)
val SecondaryText = Color(0xFF607D8B)

// STATUS COLORS
val SuccessGreen = Color(0xFF2E7D32 )
val WarningOrange = Color(0xFFEF6C00)
val ErrorRed = Color(0xFFC62828)
data class LoginResponse(
    val access_token: String,
    val token_type: String,
    val user: User
)

data class User(
    val id: Int,
    val full_name: String,
    val email: String,
    val role: String,
    val is_active: Boolean
)
data class ResidentsResponse(
    val total: Int,
    val skip: Int,
    val limit: Int,
    val users: List<User>
)

data class UpdateUserRequest(
    val full_name: String? = null,
    val email: String? = null,
    val password: String? = null,
    val is_active: Boolean? = null
)
data class UpdateUserResponse(
    val message: String,
    val user_id: Int
)



data class RegisterRequest(
    val full_name: String,
    val email: String,
    val password: String
)
data class RegisterResponse(
    val message: String,
    val user_id: Int
)

data class Service(
    val id: Int,
    val name: String,
    val description: String,
    val is_active: Boolean,
    val created_at: String
)
data class ServicesResponse(
    val total: Int,
    val skip: Int,
    val limit: Int,
    val services: List<Service>
)

data class CreateServiceRequest(
    val name: String,
    val description: String
)

data class CreateServiceResponse(
    val message: String,
    val service_id: Int
)

data class Schedule(
    val id: Int,
    val official_id: Int,
    val schedule_date: String,
    val start_time: String,
    val end_time: String,
    val max_appointments: Int,
    val is_available: Boolean
)
data class SchedulesResponse(
    val total: Int,
    val skip: Int,
    val limit: Int,
    val schedules: List<Schedule>
)
data class CreateScheduleRequest(
    val official_id: Int,
    val schedule_date: String,
    val start_time: String,
    val end_time: String,
    val max_appointments: Int
)
data class CreateScheduleResponse(
    val message: String,
    val schedule_id: Int
)
data class Appointment(
val id: Int,
val resident_id: Int,
val service_id: Int,
val schedule_id: Int,
val status: String,
val remarks: String,
val created_at: String,
val updated_at: String
)

data class AppointmentsResponse(
    val total: Int,
    val skip: Int,
    val limit: Int,
    val appointments: List<Appointment>
)
data class UpdateAppointmentRequest(
    val status: String,
    val remarks: String
)
data class UpdateAppointmentResponse(
    val message: String,
    val appointment_id: Int,
    val status: String
)


data class Notification(
    val id: Int,
    val user_id: Int,
    val appointment_id: Int,
    val message: String,
    val is_read: Boolean,
    val created_at: String
)
data class NotificationsResponse(
    val total: Int,
    val skip: Int,
    val limit: Int,
    val notifications: List<Notification>
)
data class CreateNotificationRequest(
    val user_id: Int,
    val appointment_id: Int,
    val message: String
)

data class CreateNotificationResponse(
    val message: String,
    val notification_id: Int
)
data class CreateAppointmentRequest(
    val resident_id: Int,
    val service_id: Int,
    val schedule_id: Int,
    val remarks: String
)

interface ApiService {

    @FormUrlEncoded
    @POST("login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String,
        @Field("grant_type") grantType: String = "password"
    ): Response<LoginResponse>



    @POST("users")
    suspend fun register(
        @retrofit2.http.Body request: RegisterRequest
    ): Response<RegisterResponse>
    @GET("users")
    suspend fun getResidents(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 100
    ): Response<ResidentsResponse>
    @PUT("users/{user_id}")
    suspend fun updateUser(
        @Path("user_id") userId: Int,
        @Body request: UpdateUserRequest
    ): Response<UpdateUserResponse>


    @GET("services")
    suspend fun getServices(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 100
    ): Response<ServicesResponse>
    @POST("services")
    suspend fun createService(
        @Body request: CreateServiceRequest
    ): Response<CreateServiceResponse>
    @DELETE("services/{service_id}")
    suspend fun deleteService(
        @Path("service_id") serviceId: Int
    ): Response<Unit>
    @PUT("services/{service_id}")
    suspend fun updateService(
        @Path("service_id") serviceId: Int,
        @Body request: CreateServiceRequest
    ): Response<CreateServiceResponse>
    @GET("schedules")
    suspend fun getSchedules(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 100
    ): Response<SchedulesResponse>
    @POST("schedules")
    suspend fun createSchedule(
        @Body request: CreateScheduleRequest
    ): Response<CreateScheduleResponse>
    @PUT("schedules/{schedule_id}")
    suspend fun updateSchedule(
        @Path("schedule_id") scheduleId: Int,
        @Body request: CreateScheduleRequest
    ): Response<Unit>
    @DELETE("schedules/{schedule_id}")
    suspend fun deleteSchedule(
        @Path("schedule_id") scheduleId: Int
    ): Response<Unit>


    @GET("appointments")
    suspend fun getAppointments(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 100
    ): Response<AppointmentsResponse>
    // Resident booking
    @POST("appointments")
    suspend fun createAppointment(
        @Body request: CreateAppointmentRequest
    ): Response<Map<String, Any>>

    @PUT("appointments/{appointment_id}")
    suspend fun updateAppointment(
        @Path("appointment_id") appointmentId: Int,
        @Body request: UpdateAppointmentRequest
    ): Response<UpdateAppointmentResponse>

    @DELETE("appointments/{appointment_id}")
    suspend fun deleteAppointment(
        @Path("appointment_id") appointmentId: Int
    ): Response<Unit>


    @GET("notifications")
    suspend fun getNotifications(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 100
    ): Response<NotificationsResponse>
    @POST("notifications")
    suspend fun createNotification(
        @Body request: CreateNotificationRequest
    ): Response<CreateNotificationResponse>




}

object TokenManager {
    var accessToken: String? = null
}

 
object RetrofitClient {

    private const val BASE_URL =
        "https://barangay-appointment-backend.onrender.com/"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .addInterceptor { chain ->

            val request = chain.request()
                .newBuilder()
                .apply {
                    TokenManager.accessToken?.let { token ->
                        header("Authorization", "Bearer $token")
                    }
                }
                .build()

            chain.proceed(request)
        }
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}



object AppRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"

    const val SERVICES = "services"
    const val ADD_SERVICE = "add_service"
    const val EDIT_SERVICE = "edit_service"

    const val APPOINTMENTS = "appointments"
    const val PROFILE = "profile"

    const val ADMIN = "admin"


    const val RESIDENT = "resident"
    const val RESIDENT_SERVICES = "resident_services"
    const val RESIDENT_BOOK_APPOINTMENT = "resident_book_appointment"
    const val RESIDENT_APPOINTMENTS = "resident_appointments"


    const val RESIDENTS = "residents"
    const val RESIDENT_DETAILS = "resident_details"

    const val SCHEDULES = "schedules"
    const val ADD_SCHEDULE = "add_schedule"
    const val EDIT_SCHEDULE = "edit_schedule"

    const val NOTIFICATIONS = "notifications"
    const val ADD_NOTIFICATION = "add_notification"

const val RESIDENT_NOTIFICATIONS = "resident_notifications"
    const val REPORTS = "reports"
    const val RESIDENT_PROFILE = "resident_profile"


}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            Barangay_Appointment_SystemTheme {

                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val database = remember {
                    DatabaseProvider.getDatabase(this@MainActivity)
                }

                val serviceRepository = remember {
                    ServiceRepository(
                        api = RetrofitClient.api,
                        dao = database.serviceDao()
                    )
                }


                val scheduleRepository = remember {
                    ScheduleRepository(
                        api = RetrofitClient.api,
                        dao = database.scheduleDao()
                    )
                }
                val schedulesViewModel: SchedulesViewModel = viewModel(
                    factory = SchedulesViewModelFactory(scheduleRepository)
                )
                val schedulesUiState by schedulesViewModel.uiState.collectAsState()
                val servicesViewModel: ServicesViewModel = viewModel(
                    factory = ServicesViewModelFactory(serviceRepository)
                )
                val servicesUiState by servicesViewModel.uiState.collectAsState()
                val appointmentRepository = remember {
                    AppointmentRepository(
                        api = RetrofitClient.api,
                        dao = database.appointmentDao()
                    )
                }
                val appointmentsViewModel: AppointmentsViewModel = viewModel(
                    factory = AppointmentsViewModelFactory(appointmentRepository)
                )
                val appointmentsUiState by appointmentsViewModel.uiState.collectAsState()
                val notificationRepository = remember {
                    NotificationRepository(
                        api = RetrofitClient.api,
                        dao = database.notificationDao()
                    )
                }
                val notificationsViewModel: NotificationsViewModel = viewModel(
                    factory = NotificationsViewModelFactory(notificationRepository)
                )
                val notificationsUiState by notificationsViewModel.uiState.collectAsState()


                val userRepository = remember {
                    UserRepository(
                        api = RetrofitClient.api,
                        dao = database.userDao()
                    )
                }

                val usersViewModel: UsersViewModel = viewModel(
                    factory = UsersViewModelFactory(userRepository)
                )

                val usersUiState by usersViewModel.uiState.collectAsState()


                var loginMessage by remember { mutableStateOf("") }
                var registerMessage by remember { mutableStateOf("") }

                var isRegistering by remember { mutableStateOf(false) }
                var isLoading by remember { mutableStateOf(false) }

                var selectedService by remember { mutableStateOf<Service?>(null) }
                var selectedSchedule by remember { mutableStateOf<Schedule?>(null) }
                var selectedResident by remember { mutableStateOf<User?>(null) }

                var currentUser by remember { mutableStateOf<User?>(null) }
                var accessToken by remember { mutableStateOf<String?>(null) }

                val scope = rememberCoroutineScope()


                fun bookAppointment(
                    serviceId: Int,
                    scheduleId: Int,
                    remarks: String
                ) {
                    val residentId = currentUser?.id

                    if (residentId == null) {
                        Toast.makeText(
                            this@MainActivity,
                            "Please log in again.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }

                    scope.launch {
                        try {
                            val request = CreateAppointmentRequest(
                                resident_id = residentId,
                                service_id = serviceId,
                                schedule_id = scheduleId,
                                remarks = remarks
                            )

                            val response = RetrofitClient.api.createAppointment(request)

                            if (response.isSuccessful) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Appointment booked successfully!",
                                    Toast.LENGTH_LONG
                                ).show()

                                navController.popBackStack()
                            } else {
                                val error = response.errorBody()?.string()

                                Toast.makeText(
                                    this@MainActivity,
                                    "Booking failed: ${response.code()} $error",
                                    Toast.LENGTH_LONG
                                ).show()
                            }

                        } catch (e: Exception) {
                            Toast.makeText(
                                this@MainActivity,
                                "Error: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (
                            currentRoute in listOf(
                                AppRoutes.RESIDENT,
                                AppRoutes.RESIDENT_SERVICES,
                                AppRoutes.RESIDENT_APPOINTMENTS,
                                AppRoutes.RESIDENT_NOTIFICATIONS,
                                AppRoutes.RESIDENT_PROFILE
                            )
                        ) {
                            NavigationBar {

                                NavigationBarItem(
                                    selected = currentRoute == AppRoutes.RESIDENT,
                                    onClick = {
                                        navController.navigate(AppRoutes.RESIDENT) {
                                            popUpTo(AppRoutes.RESIDENT) {
                                                inclusive = false
                                            }
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = { Text("🏠") },
                                    label = { Text("Home") }
                                )

                                NavigationBarItem(
                                    selected = currentRoute == AppRoutes.RESIDENT_SERVICES,
                                    onClick = {
                                        navController.navigate(AppRoutes.RESIDENT_SERVICES) {
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = { Text("🏢") },
                                    label = { Text("Services") }
                                )

                                NavigationBarItem(
                                    selected = currentRoute == AppRoutes.RESIDENT_APPOINTMENTS,
                                    onClick = {
                                        navController.navigate(AppRoutes.RESIDENT_APPOINTMENTS) {
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = { Text("📅") },
                                    label = { Text("Appointments") }
                                )

                                NavigationBarItem(
                                    selected = currentRoute == AppRoutes.RESIDENT_NOTIFICATIONS,
                                    onClick = {
                                        navController.navigate(AppRoutes.RESIDENT_NOTIFICATIONS) {
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = { Text("🔔") },
                                    label = { Text("Alerts") }
                                )

                                NavigationBarItem(
                                    selected = currentRoute == AppRoutes.RESIDENT_PROFILE,
                                    onClick = {
                                        navController.navigate(AppRoutes.RESIDENT_PROFILE) {
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = { Text("👤") },
                                    label = { Text("Profile") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.LOGIN,
                        modifier = Modifier.padding(innerPadding)
                    ) {


                        composable(AppRoutes.LOGIN) {
                            LoginScreen(
                                onLoginClick = { email, password ->

                                    if (email.isBlank() || password.isBlank()) {
                                        loginMessage = "Please enter your email and password."
                                    } else {
                                        scope.launch {
                                            isLoading = true

                                            try {
                                                val response = RetrofitClient.api.login(
                                                    username = email,
                                                    password = password
                                                )

                                                if (response.isSuccessful) {
                                                    val result = response.body()

                                                    if (result != null) {
                                                        accessToken = result.access_token
                                                        TokenManager.accessToken =
                                                            result.access_token
                                                        currentUser = result.user

                                                        loginMessage = ""

                                                        when (result.user.role.lowercase()) {

                                                            "admin" -> {
                                                                navController.navigate(AppRoutes.ADMIN) {
                                                                    popUpTo(AppRoutes.LOGIN) {
                                                                        inclusive = true
                                                                    }
                                                                }
                                                            }

                                                            "resident" -> {
                                                                navController.navigate(AppRoutes.RESIDENT) {
                                                                    popUpTo(AppRoutes.LOGIN) {
                                                                        inclusive = true
                                                                    }
                                                                }
                                                            }

                                                            else -> {
                                                                TokenManager.accessToken = null
                                                                accessToken = null
                                                                loginMessage =
                                                                    "Unauthorized account role."
                                                            }
                                                        }

                                                    } else {
                                                        loginMessage = "Empty server response."
                                                    }

                                                } else {
                                                    loginMessage = "Invalid email or password."
                                                }

                                            } catch (e: Exception) {
                                                loginMessage = "Connection error: ${e.message}"

                                            } finally {
                                                isLoading = false
                                            }
                                        }
                                    }
                                },

                                onRegisterClick = {
                                    navController.navigate(AppRoutes.REGISTER)
                                },

                                isLoading = isLoading
                            )
                        }


                        composable(AppRoutes.REGISTER) {
                            registerMessage = ""

                            RegisterScreen(
                                onRegisterClick = { fullName, email, password ->

                                    if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
                                        registerMessage = "Please complete all fields."
                                    } else {
                                        scope.launch {
                                            isRegistering = true

                                            try {
                                                val response = RetrofitClient.api.register(
                                                    RegisterRequest(
                                                        full_name = fullName,
                                                        email = email,
                                                        password = password
                                                    )
                                                )
                                                if (response.isSuccessful) {
                                                    loginMessage =
                                                        "Registration successful! You can now log in."
                                                    navController.popBackStack()
                                                } else {
                                                    registerMessage = when (response.code()) {
                                                        400, 409 -> "Email is already registered. Please use another email."
                                                        422 -> "Invalid information. Please check your details."
                                                        else -> "Registration failed. Error code: ${response.code()}"
                                                    }
                                                }

                                            } catch (e: Exception) {
                                                registerMessage = "Connection error: ${e.message}"
                                            } finally {
                                                isRegistering = false
                                            }
                                        }
                                    }
                                },
                                onLoginClick = {
                                    navController.popBackStack()
                                },
                                isRegistering = isRegistering,
                                registerMessage = registerMessage
                            )
                        }
                        composable(AppRoutes.SERVICES) {
                            LaunchedEffect(Unit) {
                                servicesViewModel.loadServices()
                            }
                            ServicesScreen(
                                services = servicesUiState.services,
                                isLoading = servicesUiState.isLoading,
                                errorMessage = servicesUiState.errorMessage,
                                onAddServiceClick = {
                                    navController.navigate(AppRoutes.ADD_SERVICE)
                                },
                                onEditServiceClick = { service ->
                                    selectedService = service
                                    navController.navigate(AppRoutes.EDIT_SERVICE)
                                },
                                onDeleteServiceClick = { serviceId ->
                                    servicesViewModel.deleteService(serviceId)
                                },
                                onBackClick = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(AppRoutes.ADD_SERVICE) {
                            AddServiceScreen(
                                onBackClick = {
                                    navController.popBackStack()
                                },
                                onCreateServiceClick = { name, description ->
                                    servicesViewModel.createService(name, description)
                                },
                                successMessage = servicesUiState.successMessage,
                                errorMessage = servicesUiState.errorMessage
                            )
                        }
                        composable(AppRoutes.EDIT_SERVICE) {
                            selectedService?.let { service ->
                                EditServiceScreen(
                                    service = service,
                                    onUpdateServiceClick = { id, name, description ->
                                        servicesViewModel.updateService(id, name, description)
                                    },
                                    onDeleteServiceClick = { serviceId ->
                                        servicesViewModel.deleteService(serviceId)
                                        navController.popBackStack()
                                    },
                                    onBackClick = {
                                        navController.popBackStack()
                                    },
                                    successMessage = servicesUiState.successMessage,
                                    errorMessage = servicesUiState.errorMessage
                                )
                            }
                        }
                        composable(AppRoutes.SCHEDULES) {

                            LaunchedEffect(Unit) {
                                schedulesViewModel.loadSchedules()
                            }

                            SchedulesScreen(
                                schedules = schedulesUiState.schedules,
                                isLoading = schedulesUiState.isLoading,
                                errorMessage = schedulesUiState.errorMessage,

                                onBackClick = {
                                    navController.popBackStack()
                                },

                                onAddScheduleClick = {
                                    navController.navigate(AppRoutes.ADD_SCHEDULE)
                                },

                                onEditScheduleClick = { schedule ->
                                    selectedSchedule = schedule
                                    navController.navigate(AppRoutes.EDIT_SCHEDULE)
                                },

                                onDeleteScheduleClick = { scheduleId ->
                                    schedulesViewModel.deleteSchedule(scheduleId)
                                }
                            )
                        }
                        composable(AppRoutes.ADD_SCHEDULE) {
                            AddScheduleScreen(
                                onBackClick = {
                                    navController.popBackStack()
                                },
                                onCreateScheduleClick = { officialId, date, start, end, maximum ->
                                    schedulesViewModel.createSchedule(
                                        officialId,
                                        date,
                                        start,
                                        end,
                                        maximum
                                    )
                                },
                                successMessage = schedulesUiState.successMessage,
                                errorMessage = schedulesUiState.errorMessage
                            )
                        }
                        composable(AppRoutes.EDIT_SCHEDULE) {
                            selectedSchedule?.let { schedule ->
                                EditScheduleScreen(
                                    schedule = schedule,
                                    onBackClick = {
                                        navController.popBackStack()
                                    },
                                    onUpdateScheduleClick = { id, officialId, date, start, end, maximum ->
                                        schedulesViewModel.updateSchedule(
                                            id,
                                            officialId,
                                            date,
                                            start,
                                            end,
                                            maximum
                                        )
                                    },
                                    successMessage = schedulesUiState.successMessage,
                                    errorMessage = schedulesUiState.errorMessage
                                )
                            }
                        }
                        composable(AppRoutes.APPOINTMENTS) {
                            LaunchedEffect(Unit) {
                                appointmentsViewModel.loadAppointments()
                            }

                            AppointmentsScreen(
                                appointments = appointmentsUiState.appointments,
                                isLoading = appointmentsUiState.isLoading,
                                errorMessage = appointmentsUiState.errorMessage,
                                successMessage = appointmentsUiState.successMessage,


                                onRefreshClick = {
                                    appointmentsViewModel.loadAppointments()
                                },

                                onUpdateAppointment = { id, status, remarks ->
                                    appointmentsViewModel.updateAppointment(id, status, remarks)
                                },

                                onDeleteAppointment = { id ->
                                    appointmentsViewModel.deleteAppointment(id)
                                }
                            )
                        }

                        composable(AppRoutes.NOTIFICATIONS) {

                            LaunchedEffect(Unit) {
                                notificationsViewModel.loadNotifications()
                            }

                            NotificationsScreen(
                                notifications = notificationsUiState.notifications,
                                isLoading = notificationsUiState.isLoading,
                                errorMessage = notificationsUiState.errorMessage,
                                successMessage = notificationsUiState.successMessage,

                                onRefreshClick = {
                                    notificationsViewModel.loadNotifications()
                                },

                                onAddNotificationClick = {
                                    navController.navigate(AppRoutes.ADD_NOTIFICATION)
                                }
                            )
                        }

                        composable(AppRoutes.ADD_NOTIFICATION) {

                            AddNotificationScreen(
                                onBackClick = {
                                    navController.popBackStack()
                                },

                                onCreateNotificationClick = { userId, appointmentId, message ->

                                    val request = CreateNotificationRequest(
                                        user_id = userId,
                                        appointment_id = appointmentId,
                                        message = message
                                    )

                                    notificationsViewModel.createNotification(request)

                                    navController.popBackStack()
                                }
                            )
                        }


                        composable(AppRoutes.ADD_NOTIFICATION) {

                            AddNotificationScreen(
                                onBackClick = {
                                    navController.popBackStack()
                                },

                                onCreateNotificationClick = { userId, appointmentId, message ->

                                    val request = CreateNotificationRequest(
                                        user_id = userId,
                                        appointment_id = appointmentId,
                                        message = message
                                    )

                                    notificationsViewModel.createNotification(request)

                                    navController.popBackStack()
                                }
                            )
                        }


                        composable(AppRoutes.REPORTS) {
                            LaunchedEffect(Unit) {
                                appointmentsViewModel.loadAppointments()
                            }

                            ReportsScreen(
                                appointments = appointmentsUiState.appointments,
                                isLoading = appointmentsUiState.isLoading,
                                errorMessage = appointmentsUiState.errorMessage,
                                onRefreshClick = {
                                    appointmentsViewModel.loadAppointments()
                                }
                            )
                        }

                        composable(AppRoutes.ADMIN) {
                            AdminDashboardScreen(
                                onManageServicesClick = {
                                    navController.navigate(AppRoutes.SERVICES)
                                },
                                onManageResidentsClick = {
                                    navController.navigate(AppRoutes.RESIDENTS)
                                },
                                onManageSchedulesClick = {
                                    navController.navigate(AppRoutes.SCHEDULES)
                                },
                                onManageAppointmentsClick = {
                                    navController.navigate(AppRoutes.APPOINTMENTS)
                                },
                                onManageNotificationsClick = {
                                    navController.navigate(AppRoutes.NOTIFICATIONS)
                                },
                                onViewReportsClick = {
                                    navController.navigate(AppRoutes.REPORTS)
                                },
                                onLogoutClick = {
                                    TokenManager.accessToken = null
                                    accessToken = null

                                    navController.navigate(AppRoutes.LOGIN) {
                                        popUpTo(AppRoutes.ADMIN) {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }



                        composable(AppRoutes.RESIDENTS) {

                            LaunchedEffect(Unit) {
                                usersViewModel.loadResidents()
                            }

                            ResidentsScreen(
                                residents = usersUiState.users,
                                isLoading = usersUiState.isLoading,
                                errorMessage = usersUiState.errorMessage,

                                onRefreshClick = {
                                    usersViewModel.loadResidents()
                                },

                                onBackClick = {
                                    navController.popBackStack()
                                },

                                onResidentClick = { resident ->
                                    selectedResident = resident
                                    navController.navigate(AppRoutes.RESIDENT_DETAILS)
                                }
                            )
                        }

                        composable(AppRoutes.RESIDENT_DETAILS) {

                            ResidentDetailsScreen(
                                resident = selectedResident,

                                onBackClick = {
                                    navController.popBackStack()
                                },

                                onToggleStatusClick = { resident ->

                                    val updatedStatus = !resident.is_active

                                    usersViewModel.updateUser(
                                        userId = resident.id,
                                        request = UpdateUserRequest(
                                            is_active = updatedStatus
                                        )
                                    )

                                    selectedResident = resident.copy(
                                        is_active = updatedStatus
                                    )
                                }
                            )
                        }


                        composable(AppRoutes.RESIDENT) {
                            ResidentDashboardScreen(
                                onViewServicesClick = {
                                    navController.navigate(AppRoutes.RESIDENT_SERVICES)
                                },
                                onBookAppointmentClick = {
                                    navController.navigate(AppRoutes.RESIDENT_BOOK_APPOINTMENT)
                                },
                                onMyAppointmentsClick = {
                                    navController.navigate(AppRoutes.RESIDENT_APPOINTMENTS)
                                },
                                onNotificationsClick = {
                                    navController.navigate(AppRoutes.RESIDENT_NOTIFICATIONS)
                                },
                                onMyProfileClick = {
                                    navController.navigate(AppRoutes.RESIDENT_PROFILE)
                                },
                                onLogoutClick = {
                                    TokenManager.accessToken = null
                                    accessToken = null

                                    navController.navigate(AppRoutes.LOGIN) {
                                        popUpTo(AppRoutes.RESIDENT) {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }

                        composable(AppRoutes.RESIDENT_SERVICES) {
                            LaunchedEffect(Unit) {
                                servicesViewModel.loadServices()
                            }

                            ResidentServicesScreen(
                                services = servicesUiState.services,
                                isLoading = servicesUiState.isLoading,
                                errorMessage = servicesUiState.errorMessage,

                                onBackClick = {
                                    navController.popBackStack()
                                },

                                onRefreshClick = {
                                    servicesViewModel.loadServices()
                                },

                                onBookService = { serviceId ->
                                    navController.navigate(
                                        "${AppRoutes.RESIDENT_BOOK_APPOINTMENT}?serviceId=$serviceId"
                                    )
                                }
                            )
                        }
                        composable(
                            route = "${AppRoutes.RESIDENT_BOOK_APPOINTMENT}?serviceId={serviceId}",
                            arguments = listOf(
                                navArgument("serviceId") {
                                    type = NavType.IntType
                                    defaultValue = -1
                                }
                            )
                        ) { backStackEntry ->

                            val serviceIdArgument =
                                backStackEntry.arguments?.getInt("serviceId")?.takeIf { it != -1 }

                            LaunchedEffect(Unit) {
                                servicesViewModel.loadServices()
                                schedulesViewModel.loadSchedules()
                            }

                            ResidentBookAppointmentScreen(
                                services = servicesUiState.services,
                                schedules = schedulesUiState.schedules,
                                successMessage = appointmentsUiState.successMessage,
                                errorMessage = appointmentsUiState.errorMessage,

                                onBackClick = {
                                    navController.popBackStack()
                                },

                                onBookAppointment = { serviceId, scheduleId, remarks ->

                                    val request = CreateAppointmentRequest(
                                        resident_id = currentUser!!.id,
                                        service_id = serviceId,
                                        schedule_id = scheduleId,
                                        remarks = remarks
                                    )

                                    appointmentsViewModel.createAppointment(request)
                                },

                                selectedServiceIdArgument = serviceIdArgument
                            )
                        }
                        composable(AppRoutes.RESIDENT_APPOINTMENTS) {

                            LaunchedEffect(Unit) {
                                appointmentsViewModel.loadAppointments()
                                servicesViewModel.loadServices()
                                schedulesViewModel.loadSchedules()
                            }

                            ResidentAppointmentsScreen(
                                appointments = appointmentsUiState.appointments,
                                isLoading = appointmentsUiState.isLoading,
                                errorMessage = appointmentsUiState.errorMessage,
                                successMessage = appointmentsUiState.successMessage,
                                services = servicesUiState.services,
                                schedules = schedulesUiState.schedules,

                                onRefreshClick = {
                                    appointmentsViewModel.loadAppointments()
                                    servicesViewModel.loadServices()
                                    schedulesViewModel.loadSchedules()
                                },

                                onBackClick = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(AppRoutes.RESIDENT_NOTIFICATIONS) {

                            LaunchedEffect(Unit) {
                                notificationsViewModel.loadNotifications()
                            }

                            ResidentNotificationsScreen(
                                notifications = notificationsUiState.notifications,
                                isLoading = notificationsUiState.isLoading,
                                errorMessage = notificationsUiState.errorMessage,

                                onRefreshClick = {
                                    notificationsViewModel.loadNotifications()
                                },

                                onBackClick = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(AppRoutes.RESIDENT_PROFILE) {
                            ResidentProfileScreen(
                                user = currentUser,
                                onBackClick = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }

                if (loginMessage.isNotEmpty()) {
                    AlertDialog(
                        onDismissRequest = {
                            loginMessage = ""
                        },
                        title = {
                            Text("Login Result")
                        },
                        text = {
                            Text(loginMessage)
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    loginMessage = ""
                                }
                            ) {
                                Text("OK")
                            }
                        }
                    )
                }

            }
            }
        }
    }



    @Composable
    fun ScreenTitle(
        title: String,
        subtitle: String
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium
        )
    }


@Composable
fun DashboardMenuCard(
    title: String,
    description: String,
    icon: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        Color(0xFFB2DFDB),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = icon,
                    fontSize = 25.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF12345A)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = Color(0xFF607D8B)
                )
            }

            Text(
                text = "›",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF009688)
            )
        }
    }
}
    @Composable
    fun ReusableTextField(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        isPassword: Boolean = false
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            visualTransformation = if (isPassword) {
                PasswordVisualTransformation()
            } else {
                androidx.compose.ui.text.input.VisualTransformation.None
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }


    @Composable
    fun ReusableButton(
        text: String,
        onClick: () -> Unit,
        enabled: Boolean = true
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF12345A),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF607D8B)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = text,
                fontWeight = FontWeight.Bold
            )
        }
    }


@Composable
fun LoginScreen(
    onLoginClick: (String, String) -> Unit,
    onRegisterClick: () -> Unit,
    isLoading: Boolean
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .background(
                    Color.White,
                    RoundedCornerShape(24.dp)
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // HEADER
            Box(
                modifier = Modifier
                    .size(75.dp)
                    .background(
                        Color(0xFF12345A),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "B",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "BARANGAY",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF12345A)
            )

            Text(
                text = "APPOINTMENT SYSTEM",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF009688)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Welcome Back!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF263238)
            )

            Text(
                text = "Login to access your account",
                fontSize = 14.sp,
                color = Color(0xFF607D8B)
            )

            Spacer(modifier = Modifier.height(28.dp))
            // EMAIL
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF009688),
                    focusedLabelColor = Color(0xFF009688),
                    cursorColor = Color(0xFF009688)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF009688),
                    focusedLabelColor = Color(0xFF009688),
                    cursorColor = Color(0xFF009688)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))


            Button(
                onClick = {
                    onLoginClick(email, password)
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF12345A)
                )
            ) {
                Text(
                    text = if (isLoading) "Please wait..." else "LOGIN",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(16.dp),
                    color = Color(0xFF009688)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(onClick = onRegisterClick) {
                Text(
                    text = "Don't have an account? Register",
                    color = Color(0xFF009688)
                )
            }
        }
    }
}




@Composable
fun RegisterScreen(
    onRegisterClick: (String, String, String) -> Unit,
    onLoginClick: () -> Unit,
    isRegistering: Boolean,
    registerMessage: String
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
                .background(
                    Color.White,
                    RoundedCornerShape(24.dp)
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(65.dp)
                    .background(
                        Color(0xFF12345A),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "B",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "BARANGAY",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF12345A)
            )

            Text(
                text = "APPOINTMENT SYSTEM",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF009688)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Create Account",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF263238)
            )

            Text(
                text = "Register as a Resident",
                fontSize = 14.sp,
                color = Color(0xFF607D8B)
            )

            Spacer(modifier = Modifier.height(24.dp))


            ReusableTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    passwordError = ""
                },
                label = "Full Name"
            )

            Spacer(modifier = Modifier.height(12.dp))


            ReusableTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email"
            )

            Spacer(modifier = Modifier.height(12.dp))


            ReusableTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                isPassword = true
            )

            Spacer(modifier = Modifier.height(12.dp))
// CONFIRM PASSWORD
            ReusableTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirm Password",
                isPassword = true
            )

            Spacer(modifier = Modifier.height(20.dp))
  // VALIDATION MESSAGE
            if (passwordError.isNotEmpty()) {
                Text(
                    text = passwordError,
                    color = Color(0xFFC62828),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            ReusableButton(
                text = if (isRegistering)
                    "Creating Account..."
                else
                    "Create Account",
                onClick = {
                    if (
                        fullName.isBlank() ||
                        email.isBlank() ||
                        password.isBlank() ||
                        confirmPassword.isBlank()
                    ) {
                        passwordError = "Please complete all fields."
                    } else if (
                        !android.util.Patterns.EMAIL_ADDRESS
                            .matcher(email).matches()
                    ) {
                        passwordError = "Please enter a valid email address."
                    } else if (password.length < 8) {
                        passwordError = "Password must be at least 8 characters."
                    } else if (password != confirmPassword) {
                        passwordError = "Passwords do not match."
                    } else {
                        passwordError = ""
                        onRegisterClick(fullName, email, password)
                    }
                },
                enabled = !isRegistering
            )

            if (isRegistering) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(12.dp),
                    color = Color(0xFF009688)
                )
            }


            if (registerMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = registerMessage,
                    color = Color(0xFF009688),
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(onClick = onLoginClick) {
                Text(
                    text = "Already have an account? Login",
                    color = Color(0xFF009688)
                )
            }
        }
    }
}

@Composable
fun ServicesScreen(
    services: List<Service>,
    isLoading: Boolean,
    errorMessage: String,
    onBackClick: () -> Unit,
    onAddServiceClick: () -> Unit,
    onEditServiceClick: (Service) -> Unit,
    onDeleteServiceClick: (Int) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedServiceId by remember { mutableStateOf<Int?>(null) }

    val navyBlue = Color(0xFF12345A)
    val teal = Color(0xFF009688)
    val screenBackground = Color(0xFFF3F6FA)
    val secondaryText = Color(0xFF607D8B)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground)
            .padding(16.dp)
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = navyBlue
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "BARANGAY MANAGEMENT",
                    color = Color(0xFFB2DFDB),
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Available Services",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Manage barangay services and information",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                ReusableButton(
                    text = "Back",
                    onClick = onBackClick
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ADD SERVICE BUTTON
        Button(
            onClick = onAddServiceClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = teal
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "+ Add New Service",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))


        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = teal)
            }
        }


        if (errorMessage.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFEBEE)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFC62828),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        if (!isLoading && errorMessage.isEmpty() && services.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No Services Available",
                        fontWeight = FontWeight.Bold,
                        color = navyBlue
                    )

                    Text(
                        text = "Add a new service to get started.",
                        color = secondaryText
                    )
                }
            }
        }

        if (!isLoading && services.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(services) { service ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = service.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = navyBlue
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = service.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = secondaryText
                            )

                            Spacer(modifier = Modifier.height(12.dp))


                            Text(
                                text = if (service.is_active) {
                                    "● Active"
                                } else {
                                    "● Inactive"
                                },
                                color = if (service.is_active) {
                                    Color(0xFF2E7D32)
                                } else {
                                    Color(0xFFC62828)
                                },
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    onEditServiceClick(service)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = navyBlue
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Edit Service")
                            }


                            Button(
                                onClick = {
                                    selectedServiceId = service.id
                                    showDeleteDialog = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFC62828)
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Delete Service")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                selectedServiceId = null
            },
            title = {
                Text("Confirm Delete")
            },
            text = {
                Text("Are you sure you want to delete this service?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedServiceId?.let {
                            onDeleteServiceClick(it)
                        }

                        showDeleteDialog = false
                        selectedServiceId = null
                    }
                ) {
                    Text(
                        "Delete",
                        color = Color(0xFFC62828)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        selectedServiceId = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AddServiceScreen(
    onBackClick: () -> Unit,
    onCreateServiceClick: (String, String) -> Unit,
    successMessage: String = "",
    errorMessage: String = ""
) {
    var serviceName by remember { mutableStateOf("") }
    var serviceDescription by remember { mutableStateOf("") }

    val navyBlue = Color(0xFF12345A)
    val teal = Color(0xFF009688)
    val screenBackground = Color(0xFFF3F6FA)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground)
            .padding(16.dp)
    ) {
        if (successMessage.isNotEmpty()) {
            Text(
                text = successMessage,
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color(0xFFC62828),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = navyBlue
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "BARANGAY MANAGEMENT",
                    color = Color(0xFFB2DFDB),
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Add New Service",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Create a new barangay service",
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Service Information",
                    color = navyBlue,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = serviceName,
                    onValueChange = { serviceName = it },
                    label = { Text("Service Name") },
                    placeholder = { Text("Enter service name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = serviceDescription,
                    onValueChange = { serviceDescription = it },
                    label = { Text("Description") },
                    placeholder = { Text("Enter service description") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 4
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (
                            serviceName.isNotBlank() &&
                            serviceDescription.isNotBlank()
                        ) {
                            onCreateServiceClick(
                                serviceName,
                                serviceDescription
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = teal
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Create Service",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Back",
                        color = navyBlue
                    )
                }
            }
        }
    }
}


@Composable
fun EditServiceScreen(
    service: Service,
    onBackClick: () -> Unit,
    onUpdateServiceClick: (Int, String, String) -> Unit,
    onDeleteServiceClick: (Int) -> Unit,
    successMessage: String = "",
    errorMessage: String = ""
) {
    var serviceName by remember { mutableStateOf(service.name) }
    var serviceDescription by remember {
        mutableStateOf(service.description)
    }

    val navyBlue = Color(0xFF12345A)
    val teal = Color(0xFF009688)
    val screenBackground = Color(0xFFF3F6FA)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground)
            .padding(16.dp)
    ) {
        if (successMessage.isNotEmpty()) {
            Text(
                text = successMessage,
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color(0xFFC62828),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }
        // HEADER
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = navyBlue
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "BARANGAY MANAGEMENT",
                    color = Color(0xFFB2DFDB),
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Edit Service",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Update barangay service details",
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Service Information",
                    color = navyBlue,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = serviceName,
                    onValueChange = { serviceName = it },
                    label = { Text("Service Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = serviceDescription,
                    onValueChange = { serviceDescription = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 4
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (
                            serviceName.isNotBlank() &&
                            serviceDescription.isNotBlank()
                        ) {
                            onUpdateServiceClick(
                                service.id,
                                serviceName,
                                serviceDescription
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = teal
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Update Service",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        onDeleteServiceClick(service.id)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC62828)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete Service")
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Back",
                        color = navyBlue
                    )
                }
            }
        }
    }
}


@Composable
fun SchedulesScreen(
    schedules: List<Schedule>,
    isLoading: Boolean,
    errorMessage: String,
    onBackClick: () -> Unit,
    onAddScheduleClick: () -> Unit,
    onEditScheduleClick: (Schedule) -> Unit,
    onDeleteScheduleClick: (Int) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedScheduleId by remember { mutableStateOf<Int?>(null) }

    val navyBlue = Color(0xFF12345A)
    val teal = Color(0xFF009688)
    val background = Color(0xFFF3F6FA)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .padding(16.dp)
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = navyBlue
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "BARANGAY MANAGEMENT",
                    color = Color(0xFFB2DFDB),
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Manage Schedules",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Manage barangay appointment schedules",
                    color = Color.White.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back", color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onAddScheduleClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = teal
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("+ Add New Schedule", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = teal)
            }
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color(0xFFC62828)
            )
        }

        if (!isLoading && errorMessage.isEmpty() && schedules.isEmpty()) {
            Text(
                text = "No schedules available.",
                color = Color(0xFF607D8B)
            )
        }

        if (!isLoading && schedules.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(schedules) { schedule ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(3.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                "Appointment Schedule",
                                color = navyBlue,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text("Official ID: ${schedule.official_id}")
                            Text("Date: ${schedule.schedule_date}")
                            Text("Start: ${schedule.start_time}")
                            Text("End: ${schedule.end_time}")
                            Text("Maximum Appointments: ${schedule.max_appointments}")

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = if (schedule.is_available) {
                                    "● Available"
                                } else {
                                    "● Unavailable"
                                },
                                color = if (schedule.is_available) {
                                    Color(0xFF2E7D32)
                                } else {
                                    Color(0xFFC62828)
                                },
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    onEditScheduleClick(schedule)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = navyBlue
                                )
                            ) {
                                Text("Edit Schedule")
                            }

                            Button(
                                onClick = {
                                    selectedScheduleId = schedule.id
                                    showDeleteDialog = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFC62828)
                                )
                            ) {
                                Text("Delete Schedule")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                selectedScheduleId = null
            },
            title = {
                Text("Confirm Delete")
            },
            text = {
                Text("Are you sure you want to delete this schedule?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedScheduleId?.let {
                            onDeleteScheduleClick(it)
                        }

                        showDeleteDialog = false
                        selectedScheduleId = null
                    }
                ) {
                    Text("Delete", color = Color(0xFFC62828))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        selectedScheduleId = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AddScheduleScreen(
    onBackClick: () -> Unit,
    onCreateScheduleClick: (Int, String, String, String, Int) -> Unit,
    successMessage: String = "",
    errorMessage: String = ""
) {
    var scheduleDate by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("") }
    var endTime by remember { mutableStateOf("") }
    var maxAppointments by remember { mutableStateOf("") }

    val navyBlue = Color(0xFF12345A)
    val teal = Color(0xFF009688)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (successMessage.isNotEmpty()) {
            Text(
                text = successMessage,
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color(0xFFC62828),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = navyBlue
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "BARANGAY MANAGEMENT",
                    color = Color(0xFFB2DFDB)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Add New Schedule",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Create a new appointment schedule",
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                Text(
                    "Schedule Information",
                    color = navyBlue,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = scheduleDate,
                    onValueChange = { scheduleDate = it },
                    label = { Text("Schedule Date") },
                    placeholder = { Text("YYYY-MM-DD") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text("Start Time") },
                    placeholder = { Text("HH:MM:SS") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = endTime,
                    onValueChange = { endTime = it },
                    label = { Text("End Time") },
                    placeholder = { Text("HH:MM:SS") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = maxAppointments,
                    onValueChange = { maxAppointments = it },
                    label = { Text("Maximum Appointments") },
                    placeholder = { Text("Enter maximum number") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val maximum = maxAppointments.toIntOrNull()

                        if (
                            maximum != null &&
                            maximum > 0 &&
                            scheduleDate.isNotBlank() &&
                            startTime.isNotBlank() &&
                            endTime.isNotBlank()
                        ) {
                            onCreateScheduleClick(
                                3,
                                scheduleDate,
                                startTime,
                                endTime,
                                maximum
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = teal
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Create Schedule", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back", color = navyBlue)
                }
            }
        }
    }
}

@Composable
fun EditScheduleScreen(
    schedule: Schedule,
    onBackClick: () -> Unit,
    onUpdateScheduleClick: (Int, Int, String, String, String, Int) -> Unit,
    successMessage: String = "",
    errorMessage: String = ""
) {
    var scheduleDate by remember {
        mutableStateOf(schedule.schedule_date)
    }

    var startTime by remember {
        mutableStateOf(schedule.start_time)
    }

    var endTime by remember {
        mutableStateOf(schedule.end_time)
    }

    var maxAppointments by remember {
        mutableStateOf(schedule.max_appointments.toString())
    }

    val navyBlue = Color(0xFF12345A)
    val teal = Color(0xFF009688)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (successMessage.isNotEmpty()) {
            Text(
                text = successMessage,
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color(0xFFC62828),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
            )
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = navyBlue
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "BARANGAY MANAGEMENT",
                    color = Color(0xFFB2DFDB)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Edit Schedule",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Update appointment schedule details",
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                Text(
                    "Schedule Information",
                    color = navyBlue,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = scheduleDate,
                    onValueChange = { scheduleDate = it },
                    label = { Text("Schedule Date") },
                    placeholder = { Text("YYYY-MM-DD") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text("Start Time") },
                    placeholder = { Text("HH:MM:SS") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = endTime,
                    onValueChange = { endTime = it },
                    label = { Text("End Time") },
                    placeholder = { Text("HH:MM:SS") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = maxAppointments,
                    onValueChange = { maxAppointments = it },
                    label = { Text("Maximum Appointments") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val maximum = maxAppointments.toIntOrNull()

                        if (
                            maximum != null &&
                            maximum > 0 &&
                            scheduleDate.isNotBlank() &&
                            startTime.isNotBlank() &&
                            endTime.isNotBlank()
                        ) {
                            onUpdateScheduleClick(
                                schedule.id,
                                3,
                                scheduleDate,
                                startTime,
                                endTime,
                                maximum
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = teal
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Update Schedule", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back", color = navyBlue)
                }
            }
        }
    }
}


@Composable
fun AppointmentsScreen(
    appointments: List<Appointment>,
    isLoading: Boolean,
    errorMessage: String,
    onRefreshClick: () -> Unit,
    onUpdateAppointment: (Int, String, String) -> Unit,
    onDeleteAppointment: (Int) -> Unit,
    successMessage: String = ""
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
            .padding(16.dp)
    ) {
        ScreenTitle(
            title = "Appointments",
            subtitle = "Manage resident appointments"
        )

        if (successMessage.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = successMessage,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (errorMessage.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFEBEE)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFC62828),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = onRefreshClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF12345A)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Refresh Appointments",
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            isLoading -> {
                CircularProgressIndicator(
                    color = Color(0xFF12345A)
                )
            }

            errorMessage.isNotEmpty() -> {
                Text(
                    text = "Unable to load appointments.",
                    color = Color(0xFFC62828)
                )
            }

            appointments.isEmpty() -> {
                Text(
                    text = "No appointments found.",
                    color = Color(0xFF64748B)
                )
            }

            else -> {
                LazyColumn {
                    items(appointments) { appointment ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 3.dp
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Appointment #${appointment.id}",
                                    color = Color(0xFF12345A),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text("Resident ID: ${appointment.resident_id}")
                                Text("Service ID: ${appointment.service_id}")
                                Text("Schedule ID: ${appointment.schedule_id}")
                                Text("Remarks: ${appointment.remarks}")
                                Text("Created: ${appointment.created_at}")

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Status: ${appointment.status.uppercase()}",
                                    color = when (appointment.status.lowercase()) {
                                        "approved" -> Color(0xFF2E7D32)
                                        "rejected" -> Color(0xFFC62828)
                                        "completed" -> Color(0xFF1565C0)
                                        else -> Color(0xFFED6C02)
                                    },
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        onUpdateAppointment(
                                            appointment.id,
                                            "approved",
                                            appointment.remarks
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF2E7D32)
                                    )
                                ) {
                                    Text("Approve", color = Color.White)
                                }

                                Button(
                                    onClick = {
                                        onUpdateAppointment(
                                            appointment.id,
                                            "completed",
                                            appointment.remarks
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF1565C0)
                                    )
                                ) {
                                    Text("Complete", color = Color.White)
                                }

                                Button(
                                    onClick = {
                                        onUpdateAppointment(
                                            appointment.id,
                                            "rejected",
                                            appointment.remarks
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFC62828)
                                    )
                                ) {
                                    Text("Reject", color = Color.White)
                                }

                                OutlinedButton(
                                    onClick = {
                                        onDeleteAppointment(appointment.id)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color(0xFFC62828)
                                    )
                                ) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<Notification>,
    isLoading: Boolean,
    errorMessage: String,
    onRefreshClick: () -> Unit,
    onAddNotificationClick: () -> Unit,
    successMessage: String,
) {
    val navyBlue = Color(0xFF12345A)
    val teal = Color(0xFF009688)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
            .padding(16.dp)
    ) {
        if (successMessage.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9)
                )
            ) {
                Text(
                    text = successMessage,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = navyBlue
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "BARANGAY MANAGEMENT",
                    color = Color(0xFFB2DFDB),
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Notifications",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Stay updated with barangay announcements",
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onRefreshClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Refresh Notifications", color = navyBlue)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onAddNotificationClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = teal
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                "+ Create Notification",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = teal)
            }
        }

        if (errorMessage.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFEBEE)
                )
            ) {
                Text(
                    errorMessage,
                    color = Color(0xFFC62828),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        if (!isLoading && notifications.isEmpty() && errorMessage.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Text(
                    "No notifications found.",
                    modifier = Modifier.padding(20.dp),
                    color = Color(0xFF607D8B)
                )
            }
        }

        if (!isLoading && notifications.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notifications) { notification ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(3.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                "Notification #${notification.id}",
                                color = navyBlue,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text("Resident User ID: ${notification.user_id}")
                            Text("Appointment ID: ${notification.appointment_id}")

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                "Message",
                                color = navyBlue,
                                fontWeight = FontWeight.Bold
                            )

                            Text(notification.message)

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = if (notification.is_read) {
                                    "● Read"
                                } else {
                                    "● Unread"
                                },
                                color = if (notification.is_read) {
                                    Color(0xFF2E7D32)
                                } else {
                                    Color(0xFFEF6C00)
                                },
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                "Date: ${notification.created_at}",
                                color = Color(0xFF607D8B),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddNotificationScreen(
    onBackClick: () -> Unit,
    onCreateNotificationClick: (Int, Int, String) -> Unit
) {
    var userId by remember { mutableStateOf("") }
    var appointmentId by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val navyBlue = Color(0xFF12345A)
    val teal = Color(0xFF009688)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = navyBlue
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "BARANGAY MANAGEMENT",
                    color = Color(0xFFB2DFDB),
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Create Notification",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Send a notification to a resident",
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // NOTIFICATION FORM
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                Text(
                    "Notification Information",
                    color = navyBlue,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = userId,
                    onValueChange = { userId = it },
                    label = { Text("Resident User ID") },
                    placeholder = { Text("Enter resident ID") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = appointmentId,
                    onValueChange = { appointmentId = it },
                    label = { Text("Appointment ID") },
                    placeholder = { Text("Enter appointment ID") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Notification Message") },
                    placeholder = { Text("Write your notification here") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 4
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFC62828),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        val user = userId.toIntOrNull()
                        val appointment = appointmentId.toIntOrNull()

                        if (
                            user == null ||
                            appointment == null ||
                            message.isBlank()
                        ) {
                            errorMessage = "Please enter valid IDs and a message."
                        } else {
                            errorMessage = ""

                            onCreateNotificationClick(
                                user,
                                appointment,
                                message
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = teal
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Create Notification",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Back", color = navyBlue)
                }
            }
        }
    }
}

@Composable
fun ReportsScreen(
    appointments: List<Appointment>,
    isLoading: Boolean,
    errorMessage: String,
    onRefreshClick: () -> Unit
) {
    val totalAppointments by remember(appointments) {
        derivedStateOf { appointments.size }
    }

    val pendingCount by remember(appointments) {
        derivedStateOf {
            appointments.count { it.status.equals("pending", ignoreCase = true) }
        }
    }

    val approvedCount by remember(appointments) {
        derivedStateOf {
            appointments.count { it.status.equals("approved", ignoreCase = true) }
        }
    }

    val rejectedCount by remember(appointments) {
        derivedStateOf {
            appointments.count { it.status.equals("rejected", ignoreCase = true) }
        }
    }

    val completedCount by remember(appointments) {
        derivedStateOf {
            appointments.count { it.status.equals("completed", ignoreCase = true) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ScreenTitle(
            title = "Barangay Reports",
            subtitle = "Appointment statistics and summary"
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onRefreshClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF12345A)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Refresh Reports", color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator(
                color = Color(0xFF12345A)
            )
        } else if (errorMessage.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFEBEE)
                )
            ) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFC62828),
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            Text(
                text = "Appointment Summary",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF12345A),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            ReportSummaryCard(
                title = "Total Appointments",
                count = totalAppointments,
                color = Color(0xFF12345A),
                icon = "📊"
            )

            ReportSummaryCard(
                title = "Pending Appointments",
                count = pendingCount,
                color = Color(0xFFED6C02),
                icon = "⏳"
            )

            ReportSummaryCard(
                title = "Approved Appointments",
                count = approvedCount,
                color = Color(0xFF2E7D32),
                icon = "✓"
            )

            ReportSummaryCard(
                title = "Rejected Appointments",
                count = rejectedCount,
                color = Color(0xFFC62828),
                icon = "✕"
            )

            ReportSummaryCard(
                title = "Completed Appointments",
                count = completedCount,
                color = Color(0xFF1565C0),
                icon = "★"
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Appointment Statistics",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF12345A),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Pending: $pendingCount")
                    Text("Approved: $approvedCount")
                    Text("Rejected: $rejectedCount")
                    Text("Completed: $completedCount")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Completion Rate: ${
                            if (totalAppointments > 0) {
                                (completedCount * 100) / totalAppointments
                            } else {
                                0
                            }
                        }%",
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ReportSummaryCard(
    title: String,
    count: Int,
    color: Color,
    icon: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                color = color,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    color = Color(0xFF64748B),
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = count.toString(),
                    color = color,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}


@Composable
fun ResidentsScreen(
    residents: List<User>,
    isLoading: Boolean,
    errorMessage: String,
    onRefreshClick: () -> Unit,
    onBackClick: () -> Unit,
    onResidentClick: (User) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredResidents by remember(residents) {
        derivedStateOf {
            residents.filter { resident ->
                resident.full_name.contains(searchQuery, ignoreCase = true) ||
                        resident.email.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFF12345A),
                    RoundedCornerShape(
                        bottomStart = 24.dp,
                        bottomEnd = 24.dp
                    )
                )
                .padding(20.dp)
        ) {
            Text(
                text = "Manage Residents",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "View and manage registered residents",
                color = Color(0xFFB2DFDB),
                fontSize = 14.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "TOTAL RESIDENTS",
                        color = Color(0xFF607D8B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = residents.size.toString(),
                        color = Color(0xFF12345A),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search Resident") },
                placeholder = { Text("Enter name or email") },
                leadingIcon = {
                    Text("🔍")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ERROR MESSAGE
            if (errorMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE)
                    )
                ) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFC62828),
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF009688)
                    )
                }
            }

            if (!isLoading && searchQuery.isNotEmpty() &&
                filteredResidents.isEmpty()
            ) {
                Text(
                    text = "No residents found matching your search.",
                    color = Color(0xFFC62828),
                    modifier = Modifier.padding(8.dp)
                )
            }

            // RESIDENT LIST
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredResidents) { resident ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onResidentClick(resident)
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            // RESIDENT ICON
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        Color(0xFFE0F2F1),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "👤",
                                    fontSize = 22.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = resident.full_name,
                                    color = Color(0xFF12345A),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )

                                Spacer(modifier = Modifier.height(5.dp))

                                Text(
                                    text = resident.email,
                                    color = Color(0xFF607D8B),
                                    fontSize = 13.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "Role: ${resident.role}",
                                    color = Color(0xFF009688),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Text(
                                text = "›",
                                color = Color(0xFF12345A),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ReusableButton(
                text = if (isLoading) "Refreshing..." else "Refresh Residents",
                onClick = onRefreshClick,
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF607D8B)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Back to Dashboard",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}


@Composable
fun ResidentDetailsScreen(
    resident: User?,
    onBackClick: () -> Unit,
    onToggleStatusClick: (User) -> Unit
) {
    var showStatusDialog by remember {
        mutableStateOf(false)
    }
    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ScreenTitle(
            title = "Resident Details",
            subtitle = "View resident account information"
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (resident != null) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Full Name",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = resident.full_name,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Email", style = MaterialTheme.typography.labelMedium)
                    Text(resident.email)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Role", style = MaterialTheme.typography.labelMedium)
                    Text(resident.role)

                    Spacer(modifier = Modifier.height(16.dp))

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Account Status",
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = if (resident.is_active) "Active" else "Inactive",
                        color = if (resident.is_active) Color(0xFF2E7D32)
                        else Color(0xFFC62828),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            Text("Resident information is unavailable.")
        }
        Button(
            onClick = {
                showStatusDialog = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (resident?.is_active == true)
                    "Deactivate Account"
                else
                    "Activate Account"
            )

        }
        if (showStatusDialog && resident != null) {
            AlertDialog(
                onDismissRequest = {
                    showStatusDialog = false
                },
                title = {
                    Text(
                        text = if (resident.is_active)
                            "Deactivate Account?"
                        else
                            "Activate Account?"
                    )
                },
                text = {
                    Text(
                        text = if (resident.is_active)
                            "Are you sure you want to deactivate this resident? They will no longer be able to log in."
                        else
                            "Are you sure you want to activate this resident's account?"
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onToggleStatusClick(resident)
                            showStatusDialog = false
                        }
                    ) {
                        Text(
                            text = if (resident.is_active)
                                "Deactivate"
                            else
                                "Activate"
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showStatusDialog = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        ReusableButton(
            text = "Back to Residents",
            onClick = onBackClick
        )
    }
}



    // ADMIN DASHBOARD

@Composable
fun AdminDashboardScreen(
    onLogoutClick: () -> Unit,
    onManageServicesClick: () -> Unit,
    onManageResidentsClick: () -> Unit,
    onManageSchedulesClick: () -> Unit,
    onManageAppointmentsClick: () -> Unit,
    onManageNotificationsClick: () -> Unit,
    onViewReportsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // DASHBOARD HEADER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFF12345A),
                    RoundedCornerShape(20.dp)
                )
                .padding(24.dp)
        ) {
            Text(
                text = "BARANGAY ADMIN",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB2DFDB)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Admin Dashboard",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Welcome, Administrator!",
                fontSize = 14.sp,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "SYSTEM MANAGEMENT",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF607D8B)
        )

        Spacer(modifier = Modifier.height(12.dp))

        DashboardMenuCard(
            title = "Manage Residents",
            description = "View and manage registered residents.",
            icon = "👥",
            onClick = onManageResidentsClick
        )

        DashboardMenuCard(
            title = "Manage Services",
            description = "Add, edit, and remove barangay services.",
            icon = "🏢",
            onClick = onManageServicesClick
        )

        DashboardMenuCard(
            title = "Manage Schedules",
            description = "Manage available appointment schedules.",
            icon = "📅",
            onClick = onManageSchedulesClick
        )

        DashboardMenuCard(
            title = "Manage Appointments",
            description = "View and manage resident appointments.",
            icon = "📝",
            onClick = onManageAppointmentsClick
        )

        // NOTIFICATIONS
        DashboardMenuCard(
            title = "Manage Notifications",
            description = "View notifications for residents.",
            icon = "🔔",
            onClick = onManageNotificationsClick
        )

        DashboardMenuCard(
            title = "View Reports",
            description = "Review barangay appointment reports.",
            icon = "📊",
            onClick = onViewReportsClick
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onLogoutClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFC62828),
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Logout",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}


@Composable
fun ResidentDashboardScreen(
    onLogoutClick: () -> Unit,
    onViewServicesClick: () -> Unit,
    onBookAppointmentClick: () -> Unit,
    onMyAppointmentsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onMyProfileClick: () -> Unit
) {
    val menuItemCount by remember {
        derivedStateOf { 5 }
    }
    Column(


        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFF12345A),
                    RoundedCornerShape(20.dp)
                )
                .padding(24.dp)
        ) {
            Text(
                text = "BARANGAY SERVICES",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB2DFDB)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Resident Dashboard",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Welcome to Barangay Services!",
                fontSize = 14.sp,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "AVAILABLE SERVICES",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF607D8B)
        )
        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                listOf(
                    "Clearance",
                    "Residency",
                    "Indigency",
                    "Business"
                )
            ) { category ->

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Text(
                        text = category,
                        modifier = Modifier.padding(
                            horizontal = 18.dp,
                            vertical = 14.dp
                        ),
                        color = Color(0xFF12345A),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "$menuItemCount resident menu options",
            fontSize = 12.sp,
            color = Color.Gray
        )


        Spacer(modifier = Modifier.height(12.dp))

        DashboardMenuCard(
            title = "View Barangay Services",
            description = "Explore available barangay services.",
            icon = "🏢",
            onClick = onViewServicesClick
        )

        DashboardMenuCard(
            title = "Book an Appointment",
            description = "Schedule an appointment with the barangay.",
            icon = "📅",
            onClick = onBookAppointmentClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "MY ACCOUNT",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF607D8B)
        )

        Spacer(modifier = Modifier.height(12.dp))

        DashboardMenuCard(
            title = "My Appointments",
            description = "View your appointment records and status.",
            icon = "📝",
            onClick = onMyAppointmentsClick
        )

        DashboardMenuCard(
            title = "Notifications",
            description = "Check your latest barangay announcements.",
            icon = "🔔",
            onClick = onNotificationsClick
        )

        DashboardMenuCard(
            title = "My Profile",
            description = "View your personal account information.",
            icon = "👤",
            onClick = onMyProfileClick
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onLogoutClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFC62828),
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Logout",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun ResidentServicesScreen(
    services: List<Service>,
    isLoading: Boolean,
    errorMessage: String,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onBookService: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFF12345A),
                    RoundedCornerShape(
                        bottomStart = 24.dp,
                        bottomEnd = 24.dp
                    )
                )
                .padding(20.dp)
        ) {
            Text(
                "Barangay Services",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Available services for residents",
                color = Color(0xFFB2DFDB),
                fontSize = 14.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            ReusableButton(
                text = if (isLoading) "Refreshing..." else "Refresh Services",
                onClick = onRefreshClick,
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF009688))
                }
            } else if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = Color(0xFFC62828))
            } else if (services.none { it.is_active }) {
                Text(
                    "No services are currently available.",
                    color = Color(0xFF607D8B)
                )
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    services.filter { it.is_active }.forEach { service ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp)
                            ) {
                                Text(
                                    service.name,
                                    color = Color(0xFF12345A),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    service.description,
                                    color = Color(0xFF607D8B),
                                    fontSize = 14.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    "AVAILABLE",
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        onBookService(service.id)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF12345A)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        "Book This Service",
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF607D8B)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Back to Dashboard", color = Color.White)
            }
        }
    }
}

@Composable
fun ResidentBookAppointmentScreen(
    services: List<Service>,
    schedules: List<Schedule>,
    onBackClick: () -> Unit,
    onBookAppointment: (Int, Int, String) -> Unit,
    selectedServiceIdArgument: Int? = null,
    successMessage: String = "",
    errorMessage: String = ""
) {
    var selectedServiceId by remember { mutableStateOf<Int?>(selectedServiceIdArgument) }
    var selectedScheduleId by remember { mutableStateOf<Int?>(null) }
    var remarks by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
    ) {
        if (successMessage.isNotEmpty()) {
            Text(
                text = successMessage,
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.Bold
            )
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color(0xFFC62828),
                fontWeight = FontWeight.Bold
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFF12345A),
                    RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
                .padding(20.dp)
        ) {
            Text(
                "Book an Appointment",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Choose a service and available schedule",
                color = Color(0xFFB2DFDB),
                fontSize = 14.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                "1. Select Barangay Service",
                color = Color(0xFF12345A),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            val activeServices = services.filter { it.is_active }

            if (activeServices.isEmpty()) {
                Text("No active services available.")
            }

            activeServices.forEach { service ->
                val selected = selectedServiceId == service.id

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable {
                            selectedServiceId = service.id
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected)
                            Color(0xFFE0F2F1)
                        else
                            Color.White
                    ),
                    border = if (selected)
                        BorderStroke(2.dp, Color(0xFF009688))
                    else null,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            service.name,
                            color = Color(0xFF12345A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            service.description,
                            color = Color(0xFF607D8B)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            if (selected) "✓ Selected" else "Tap to select",
                            color = Color(0xFF009688),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "2. Select Available Schedule",
                color = Color(0xFF12345A),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            val availableSchedules = schedules.filter { it.is_available }

            if (availableSchedules.isEmpty()) {
                Text("No available schedules.")
            }

            availableSchedules.forEach { schedule ->
                val selected = selectedScheduleId == schedule.id

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable {
                            selectedScheduleId = schedule.id
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected)
                            Color(0xFFE0F2F1)
                        else
                            Color.White
                    ),
                    border = if (selected)
                        BorderStroke(2.dp, Color(0xFF009688))
                    else null,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Date: ${schedule.schedule_date}",
                            color = Color(0xFF12345A),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Time: ${schedule.start_time} - ${schedule.end_time}",
                            color = Color(0xFF607D8B)
                        )
                        Text(
                            "Maximum Appointments: ${schedule.max_appointments}",
                            color = Color(0xFF607D8B)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            if (selected) "✓ Selected" else "Tap to select",
                            color = Color(0xFF009688),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "3. Additional Remarks",
                color = Color(0xFF12345A),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            ReusableTextField(
                value = remarks,
                onValueChange = { remarks = it },
                label = "Remarks (Optional)"
            )

            Spacer(modifier = Modifier.height(20.dp))

            ReusableButton(
                text = "Book Appointment",
                onClick = {
                    val serviceId = selectedServiceId
                    val scheduleId = selectedScheduleId

                    if (serviceId != null && scheduleId != null) {
                        onBookAppointment(serviceId, scheduleId, remarks)
                    }
                },
                enabled = selectedServiceId != null &&
                        selectedScheduleId != null
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF607D8B)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Back", color = Color.White)
            }
        }
    }
}
@Composable
fun ResidentAppointmentsScreen(
    appointments: List<Appointment>,
    services: List<Service>,
    schedules: List<Schedule>,
    isLoading: Boolean,
    errorMessage: String,
    successMessage: String = "",
    onRefreshClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
    ) {
        // HEADER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFF12345A),
                    RoundedCornerShape(
                        bottomStart = 24.dp,
                        bottomEnd = 24.dp
                    )
                )
                .padding(20.dp)
        ) {
            Text(
                text = "My Appointments",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "View your appointment records and status",
                color = Color(0xFFB2DFDB),
                fontSize = 14.sp
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
        ) {
            ReusableButton(
                text = if (isLoading) "Refreshing..." else "Refresh Appointments",
                onClick = onRefreshClick,
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF009688)
                    )
                }
            } else if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFC62828)
                )
            } else if (appointments.isEmpty()) {
                Text(
                    text = "You have no appointments yet.",
                    color = Color(0xFF607D8B)
                )
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    appointments.forEach { appointment ->

                        val serviceName = services.find {
                            it.id == appointment.service_id
                        }?.name ?: "Unknown Service"

                        val schedule = schedules.find {
                            it.id == appointment.schedule_id
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Appointment #${appointment.id}",
                                    color = Color(0xFF12345A),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text("Service: $serviceName")

                                Text(
                                    "Schedule Date: ${schedule?.schedule_date ?: "Not available"}"
                                )

                                Text(
                                    "Time: ${schedule?.start_time ?: "--"} - ${schedule?.end_time ?: "--"}"
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    "Status: ${appointment.status.uppercase()}",
                                    color = Color(0xFF009688),
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text("Remarks: ${appointment.remarks}")
                                Text("Date Created: ${appointment.created_at}")
                            }
                        }
                    }
                }
            }
        }

        // BACK BUTTON
        Button(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF607D8B)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Back to Dashboard",
                color = Color.White
            )
        }
    }
}@Composable
fun ResidentNotificationsScreen(
    notifications: List<Notification>,
    isLoading: Boolean,
    errorMessage: String,
    onRefreshClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFF12345A),
                    RoundedCornerShape(
                        bottomStart = 24.dp,
                        bottomEnd = 24.dp
                    )
                )
                .padding(20.dp)
        ) {
            Text(
                text = "My Notifications",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Stay updated with your appointments",
                color = Color(0xFFB2DFDB),
                fontSize = 14.sp
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
        ) {
            ReusableButton(
                text = if (isLoading) "Refreshing..." else "Refresh Notifications",
                onClick = onRefreshClick,
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF009688)
                    )
                }
            } else if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFC62828)
                )
            } else if (notifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🔔", fontSize = 42.sp)

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "No Notifications Yet",
                            color = Color(0xFF12345A),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Your appointment updates will appear here.",
                            color = Color(0xFF607D8B),
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    notifications.forEach { notification ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                // NOTIFICATION HEADER
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Appointment Update",
                                        color = Color(0xFF12345A),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = if (notification.is_read) "READ" else "UNREAD",
                                        color = if (notification.is_read)
                                            Color(0xFF607D8B)
                                        else
                                            Color(0xFF009688),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // MESSAGE
                                Text(
                                    text = notification.message,
                                    color = Color(0xFF263238),
                                    fontSize = 15.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Divider(color = Color(0xFFE0E0E0))

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "Appointment ID: ${notification.appointment_id}",
                                    color = Color(0xFF607D8B),
                                    fontSize = 13.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "Date: ${notification.created_at}",
                                    color = Color(0xFF607D8B),
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF607D8B)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Back to Dashboard",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
@Composable
fun ResidentProfileScreen(
    user: User?,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFF12345A),
                    RoundedCornerShape(
                        bottomStart = 24.dp,
                        bottomEnd = 24.dp
                    )
                )
                .padding(20.dp)
        ) {
            Text(
                text = "My Profile",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "View your account information",
                color = Color(0xFFB2DFDB),
                fontSize = 14.sp
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (user != null) {
                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            Color(0xFF12345A),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = user.full_name.firstOrNull()?.uppercase() ?: "U",
                        color = Color.White,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = user.full_name,
                    color = Color(0xFF12345A),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = user.email,
                    color = Color(0xFF607D8B),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "Account Information",
                            color = Color(0xFF12345A),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        ProfileInfoItem(
                            label = "Full Name",
                            value = user.full_name
                        )

                        ProfileInfoItem(
                            label = "Email Address",
                            value = user.email
                        )

                        ProfileInfoItem(
                            label = "Account Role",
                            value = user.role
                        )

                        ProfileInfoItem(
                            label = "Account Status",
                            value = if (user.is_active) "Active" else "Inactive",
                            valueColor = if (user.is_active)
                                Color(0xFF2E7D32)
                            else
                                Color(0xFFC62828)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "User information is not available.",
                    color = Color(0xFFC62828),
                    fontSize = 16.sp
                )
            }
        }

        Button(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF607D8B)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Back to Dashboard",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ProfileInfoItem(
    label: String,
    value: String,
    valueColor: Color = Color(0xFF263238)
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Text(
            text = label,
            color = Color(0xFF607D8B),
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = value,
            color = valueColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}