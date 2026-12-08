/*
Permissions - Simple Practice Answers

This file contains short answers for the theory questions,
the runnable Kotlin denial-state model, and Android Studio examples.
*/


// ==================================================
// Part A - Theory
// ==================================================

/*
1. Permission workflow

   The four steps are:
   1. Decide whether the app needs a permission at all.
   2. Choose the correct permission category.
   3. Declare it in AndroidManifest.xml when required.
   4. Request it at the correct time and handle the result.

   Best option: use Android's photo or document picker.
   The app does not need storage or camera permission because Android handles
   the selected photo and gives the app temporary access.


2. Permission categories

   Install-time permissions:
   - Granted while the app is installed.
   - The app normally needs no request dialog.

   Runtime permissions:
   - The user chooses Allow or Don't allow while the app is running.

   Special permissions:
   - The user enables or disables them in Android Settings.

   The category decides whether we need:
   - only a manifest declaration,
   - a runtime request,
   - or a Settings screen and a later permission check.


3. Normal permissions

   Normal permissions protect low-risk access.
   They do not need a runtime check or dialog.

   The manifest declaration is normally enough. Missing it causes
   SecurityException.

   Lecture examples:
   - INTERNET
   - ACCESS_NETWORK_STATE
   - BLUETOOTH


4. Signature permissions

   A signature permission is granted only to apps signed with the same
   certificate as the app that declares it.

   Declaration:
   android:protectionLevel="signature"

   Wallet is granted if it uses the same signing certificate.
   A stranger app is denied.
   No user dialog is shown.


5. Install-time permissions

   Install-time permissions are shown in the Play Store/app installation
   consent flow and are handled during installation.

   The app receives them automatically after installation.

   There are two kinds:
   - Normal
   - Signature


6. Runtime permission versions

   Runtime permissions started with API 23 (Android 6).

   If an app runs on API 22 or lower, Android grants runtime-type
   permissions at install time. The app cannot show a runtime dialog.

   Example model:
   granted(kind, sdk):
   - sdk < 23: runtime permission is considered granted at install time
   - sdk >= 23: grant depends on user choice


7. Runtime denial states

   State 1 - Not asked:
   - granted = false
   - rationale = false
   - dialog can be shown

   State 2 - Denied once:
   - granted = false
   - rationale = true
   - explain why the permission is needed
   - still show the request dialog

   State 3 - Denied twice:
   - granted = false
   - rationale = true or false depending on system state
   - no dialog; Android denies immediately
   - open app settings for the user


8. Accompanist camera state

   rememberPermissionState returns:
   - status.isGranted: permission is granted
   - status.shouldShowRationale: explain the request
   - remaining state: ask for permission

   It keeps the state in Compose memory across recomposition.
   ExperimentalPermissionsApi means this Accompanist API may change.


9. RequestPermission without Accompanist

   Use rememberLauncherForActivityResult(
       ActivityResultContracts.RequestPermission()
   ).

   ContextCompat.checkSelfPermission(context, permission)
   reads the current state.

   Activity shouldShowRequestPermissionRationale(permission)
   tells whether an explanation should be shown.


10. Multiple location permissions

    RequestMultiplePermissions returns Map<String, Boolean>.
    Each key is a permission name and each value is granted or denied.

    Map<String, Boolean>:
    - both true: precise location
    - fine false, coarse true: approximate location
    - both false: no location

    The system combines location permissions into one related dialog.
    If both are denied, disable location features and allow normal app use.


11. Special permissions

   Special permissions are not ordinary runtime permissions.
   The app sends the user to Settings and then re-checks the result.

   Permission table:

   - SYSTEM_ALERT_WINDOW
     Check: Settings.canDrawOverlays(context)

   - WRITE_SETTINGS
     Check: Settings.System.canWrite(context)

   - MANAGE_EXTERNAL_STORAGE
     Check: Environment.isExternalStorageManager()

   - REQUEST_INSTALL_PACKAGES
     Check: packageManager.canRequestPackageInstalls()

   - ACCESS_BACKGROUND_LOCATION
     Check: ContextCompat.checkSelfPermission(
         context,
         Manifest.permission.ACCESS_BACKGROUND_LOCATION
     ) == PackageManager.PERMISSION_GRANTED


12. Overlay permission

    Pattern:
    1. Check the real permission.
    2. Open Settings.
    3. Check again when the app resumes.

    Returning from Settings does not call the runtime request callback.

    Use LifecycleEventEffect(Lifecycle.Event.ON_RESUME) to run
    Settings.canDrawOverlays(context) again.


13. Background location

    Request ACCESS_FINE_LOCATION first.
    Only after it is granted, request ACCESS_BACKGROUND_LOCATION.

    Android 10 (API 29+) has a separate background-location request because
    background access is more sensitive.

    Wrap the second step with SDK_INT >= Q because older Android versions
    do not have this permission.


14. Permission groups

    A permission group groups related permissions.
    Android may show one dialog for a group instead of several dialogs.

    Examples:
    - Location
    - Contacts
    - Camera

    Do not rely on dialog count or group membership. Check every permission
    the app actually needs because Android behavior can change.


15. Manifest declaration

    A CAMERA request cannot work if CAMERA is missing from the manifest.

    - Install-time/normal/some signature permissions:
      declare them in the manifest.
    - Runtime/some special permissions:
      declare them and then request or enable them through the app flow.

    android:maxSdkVersion is used when a permission is needed only on old
    Android versions.
    Example: WRITE_EXTERNAL_STORAGE with maxSdkVersion="32".


16. Camera hardware feature

    required="true" filters the app out on devices without a camera.
    required="false" leaves the app visible on those devices.

    With required="false", the code must check:
    context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)

    "visibleOn" idea:
    - camera and permission granted: usable
    - camera exists but permission denied: installable, but ask for permission
    - no camera but feature is optional: installable, but hide camera controls
    - camera is required: device/store filtering hides the app


17. Only-this-time permission

    "Only this time" is temporary permission.
    Android may revoke it after the app moves to the background or later.

    Never cache granted = true forever.
    Re-read permission state with ON_RESUME.


18. Auto-reset and revoke

    Android 11+ can reset permissions for apps that the user has not used.
    The app should handle this as a new permission request.
    The user can disable reset from:
    Settings > Apps > Auto revoke permissions.

    Android 13 can remove permissions that are no longer needed using:
    revokeSelfPermissionOnKill(permission)

    This improves privacy and leaves fewer old permissions enabled.


19. Version changes

    API 23:
    Runtime permissions were introduced. Dangerous permissions need dialogs.

    API 30:
    "Only this time" became available, plus more automatic permission cleanup.

    API 33:
    POST_NOTIFICATIONS became a runtime permission.

    POST_NOTIFICATIONS should not be requested below API 33 because older
    Android versions handle notifications by install-time behavior or notification
    settings instead.
*/


// ==================================================
// Runnable Task 1 - Permission model
// ==================================================

data class PermissionModel(
    val granted: Boolean = false,
    private var denialCount: Int = 0
) {
    val rationale: Boolean
        get() = denialCount == 1

    val dialogShows: Boolean
        get() = denialCount < 2

    fun request(userAllows: Boolean): PermissionModel {
        if (!dialogShows) {
            return copy(denialCount = denialCount)
        }

        if (userAllows) {
            return copy(granted = true, denialCount = denialCount)
        }

        val newDenialCount = denialCount + 1
        return copy(granted = false, denialCount = newDenialCount)
    }
}

fun main() {
    var model = PermissionModel()

    println("Initial: granted=${model.granted}, rationale=${model.rationale}, dialogShows=${model.dialogShows}")

    model = model.request(userAllows = false)
    println("Deny 1: granted=${model.granted}, rationale=${model.rationale}, dialogShows=${model.dialogShows}")

    model = model.request(userAllows = false)
    println("Deny 2: granted=${model.granted}, rationale=${model.rationale}, dialogShows=${model.dialogShows}")

    if (!model.dialogShows) {
        println("Request after two denials: no dialog, denied immediately")
    }

    model = model.copy(denialCount = 0)
    model = model.request(userAllows = true)
    println("Allow: granted=${model.granted}, rationale=${model.rationale}, dialogShows=${model.dialogShows}")
}


/*
The main function produces a denial, two-denial lock, and allow result.
In a real app, after two denials open application settings instead.
*/


// ==================================================
// Hands-on Android snippets
// ==================================================

/*
Task 2 - Normal permissions

Manifest:
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

No runtime dialog is needed because both are normal permissions.
Android grants them at install time.
*/

/*
Example network check:

val connectivityManager =
    context.getSystemService(Context.CONNECTIVITY_SERVICE)
        as ConnectivityManager

val network = connectivityManager.activeNetwork
val capabilities =
    connectivityManager.getNetworkCapabilities(network)

val isOnline =
    capabilities?.hasCapability(
        NetworkCapabilities.NET_CAPABILITY_INTERNET
    ) == true

Text(if (isOnline) "Online" else "Offline")

For automatic updates, use NetworkCallback or a Flow from ConnectivityManager.
*/


/*
Task 3 - Camera

Manifest:
<uses-permission android:name="android.permission.CAMERA" />

Accompanist screen:

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen() {
    val cameraPermission =
        rememberPermissionState(Manifest.permission.CAMERA)

    when {
        cameraPermission.status.isGranted -> {
            Text("Camera permission granted")
        }

        cameraPermission.status.shouldShowRationale -> {
            Text("Camera is needed to take photos")
            Button(onClick = cameraPermission::launchPermissionRequest) {
                Text("Allow camera")
            }
        }

        else -> {
            Button(onClick = cameraPermission::launchPermissionRequest) {
                Text("Request camera")
            }
        }
    }
}

After two permanent denials, open:
Settings.ACTION_APPLICATION_DETAILS_SETTINGS
with a Uri for package:<your package name>.
*/


/*
Task 4 - Overlay

Switch:

@Composable
fun OverlayScreen() {
    val context = LocalContext.current
    var canDraw by remember {
        mutableStateOf(Settings.canDrawOverlays(context))
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        canDraw = Settings.canDrawOverlays(context)
    }

    Switch(
        checked = canDraw,
        onCheckedChange = {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
            context.startActivity(intent)
        }
    )
}
*/


/*
Task 5 - Location

val locationPermissions = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
) { result ->
    val fine =
        result[Manifest.permission.ACCESS_FINE_LOCATION] == true
    val coarse =
        result[Manifest.permission.ACCESS_COARSE_LOCATION] == true

    // precise = fine
    // approximate = !fine && coarse
    // none = !fine && !coarse
}

Re-check on resume:

LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    val fine = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val coarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    // Update precise, approximate, or none state.
}
*/


/*
Task 6 - Notification permission

Manifest for API 33+:
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    // Request POST_NOTIFICATIONS.
} else {
    // Notification permission is already part of the installed app behavior.
    // Do not show an Android 13 runtime request.
}

After granted:
- Create a NotificationChannel on API 26+.
- Build a NotificationCompat notification.
- Use NotificationManagerCompat.notify().

API 32 behavior: no runtime notification dialog.
API 34 behavior: Android asks for POST_NOTIFICATIONS at runtime.
*/
