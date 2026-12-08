// 1. Variables

fun runSensorLogExercise() {
    val city = "Tashkent"
    var temperature = 18.5

    println("City: $city, temperature: $temperature")

    temperature = 19.2
    println("Updated temperature: $temperature")

    // city = "Samarkand"
    // Compile error: Val cannot be reassigned
}

fun runVendingMachineExercise() {
    val itemPrice = 3000
    var stock = 10
    var totalCollected = 0

    repeat(3) {
        stock--
        totalCollected += itemPrice
        println("Stock: $stock, Total collected: $totalCollected")
    }

    println("Grand total collected: $totalCollected")
}


// 2. Strings

fun printReceipt(item: String, price: Int) {
    val receipt = """
        Item: "$item"
        Price: ${'$'}$price
        Thank you for your purchase!
    """.trimIndent()

    println(receipt)
}


// 3. Basic types

fun printTypeInferenceExamples() {
    println("9 / 4 = ${9 / 4} (Int)")
    println("9.0 / 4 = ${9.0 / 4} (Double)")
    println("9 % 4 = ${9 % 4} (Int)")
    println("9 / 4.0 = ${9 / 4.0} (Double)")
    println("2 + 3 * 5 = ${2 + 3 * 5} (Int)")
    println("(2 + 3) * 5 = ${(2 + 3) * 5} (Int)")
}


// 4. Collections

fun runPlaylistExercise() {
    val defaultPlaylist = listOf(
        "Song A",
        "Song B",
        "Song C",
        "Song D",
        "Song E"
    )

    // defaultPlaylist.add("Song F")
    // Compile error: Unresolved reference: add

    val likedSongs = mutableListOf<String>()
    likedSongs.add("Song A")
    likedSongs.add("Song C")
    likedSongs.add("Song F")

    println("Default playlist: $defaultPlaylist")
    println("Liked songs: $likedSongs")
}

fun runCafeMenuExercise() {
    val menu = mapOf(
        "Coffee" to 15000,
        "Tea" to 10000,
        "Croissant" to 12000,
        "Bagel" to 18000
    )

    for ((item, price) in menu) {
        println("$item costs $price")
    }

    println("Total menu price: ${menu.values.sum()}")

    val cheapest = menu.minByOrNull { it.value }
    val priciest = menu.maxByOrNull { it.value }

    println("Cheapest: ${cheapest?.key}")
    println("Most expensive: ${priciest?.key}")
}

fun runAttendanceExercise() {
    val signIns = listOf(
        "Aziz",
        "Nodira",
        "Aziz",
        "Bekzod",
        "Nodira",
        "Aziz"
    )

    val uniqueStudents: Set<String> = signIns.toSet()
    val attendance: Map<String, Boolean> = uniqueStudents.associateWith { true }

    println("Attendance: $attendance")
    println("Unique students present: ${attendance.size}")
}


// 5. Control flow

fun grade(score: Int): String = when {
    score >= 90 -> "A"
    score >= 80 -> "B"
    score >= 70 -> "C"
    score >= 60 -> "D"
    else -> "F"
}

fun runCountdownExercise() {
    for (number in 25 downTo 0 step 5) {
        println(number)
    }
    println("Liftoff!")
}

fun runPinExercise() {
    val attempts = listOf(1111, 4321, 9999)
    val correctPin = 4321
    var index = 0
    var unlocked = false

    while (index < attempts.size && !unlocked) {
        val attempt = attempts[index]

        if (attempt == correctPin) {
            unlocked = true
        } else {
            println("Wrong PIN: $attempt")
        }

        index++
    }

    println(if (unlocked) "Card unlocked" else "Card locked")

    // A do-while loop would read attempts[0] before checking an empty list,
    // causing an IndexOutOfBoundsException.
}

fun runFizzBuzzExercise() {
    for (number in 1..30) {
        val output = when {
            number % 15 == 0 -> "FizzBuzz"
            number % 3 == 0 -> "Fizz"
            number % 5 == 0 -> "Buzz"
            else -> number.toString()
        }

        println(output)
    }
}


// 6. Functions

fun notify(message: String, channel: String = "Email"): String =
    "[$channel] $message"

fun absoluteValue(number: Int): Int =
    if (number < 0) -number else number

fun isPassing(score: Int): Boolean = score >= 60

fun digitSum(number: Int): Int {
    var remaining = number
    var sum = 0

    while (remaining > 0) {
        sum += remaining % 10
        remaining /= 10
    }

    return sum
}


// 7. Classes

data class Book(
    val title: String,
    val author: String,
    val pages: Int
)

class Student(
    val name: String,
    val grades: List<Int>
) {
    fun average(): Double =
        if (grades.isEmpty()) 0.0 else grades.sum().toDouble() / grades.size
}


// 8. Null safety

fun describeStringExplicit(maybeString: String?): String {
    if (maybeString != null && maybeString.isNotEmpty()) {
        return maybeString
    }
    return "empty or null"
}

fun describeStringElvis(maybeString: String?): String =
    maybeString?.takeIf { it.isNotEmpty() } ?: "empty or null"


// 9. Naming conventions

const val MAX_RETRIES = 3
const val PI = 3.14159
const val DEFAULT_TIMEOUT = 30

fun getUserName(): String = "Diyor"


fun main() {
    println("=== 1.1 Sensor log ===")
    runSensorLogExercise()

    println("\n=== 1.2 Vending machine ===")
    runVendingMachineExercise()

    println("\n=== 2.1 Order confirmation ===")
    val customer = "Diyor"
    val total = 145000
    println("Hi $customer, your order of $total so'm is confirmed.")
    println("Free delivery: ${if (total >= 100000) "Yes" else "No"}")

    println("\n=== 2.2 Printable receipt ===")
    printReceipt("Kotlin Mug", 12)
    printReceipt("Kotlin Sticker Pack", 5)

    println("\n=== 3.1 Type inference ===")
    printTypeInferenceExamples()

    println("\n=== 4.1 Playlist ===")
    runPlaylistExercise()

    println("\n=== 4.2 Cafe menu ===")
    runCafeMenuExercise()

    println("\n=== 4.3 Attendance ===")
    runAttendanceExercise()

    println("\n=== 5.1 Grades ===")
    val score = 85
    println("Grade for $score: ${grade(score)}")

    println("\n=== 5.2 Countdown ===")
    runCountdownExercise()

    println("\n=== 5.3 PIN entry ===")
    runPinExercise()

    println("\n=== 5.4 FizzBuzz ===")
    runFizzBuzzExercise()

    println("\n=== 6.1 Notifications ===")
    println(notify("Server restarted"))
    println(notify("Server restarted", "SMS"))
    println(notify(channel = "Push", message = "Server restarted"))

    println("\n=== 6.2 Absolute value ===")
    println(absoluteValue(-12))
    println(absoluteValue(12))

    println("\n=== 6.3 Filtering ===")
    val scores = listOf(45, 60, 82, 59, 91, 60, 33)
    println("Passing scores: ${scores.filter { isPassing(it) }}")

    println("\n=== 6.4 Digit sum ===")
    println("Digit sum of 1234: ${digitSum(1234)}")
    println("Digit sum of 507: ${digitSum(507)}")

    println("\n=== 7.1 and 7.2 Book ===")
    val atomicHabits = Book("Atomic Habits", "James Clear", 320)
    val kotlinBook = Book("Kotlin in Action", "Dmitry Jemerov", 360)

    println("${atomicHabits.title} by ${atomicHabits.author}")
    println("${kotlinBook.title} by ${kotlinBook.author}")
    println("Atomic Habits: $atomicHabits")

    val sameBook = Book("Atomic Habits", "James Clear", 320)
    val revisedEdition = atomicHabits.copy(pages = 340)
    println("Equal books: ${atomicHabits == sameBook}")
    println("Revised edition: $revisedEdition")

    println("\n=== 7.3 Student averages ===")
    val amina = Student("Amina", listOf(85, 90, 78))
    val diyor = Student("Diyor", listOf(60, 72, 68, 74))
    println("${amina.name}: ${amina.average()}")
    println("${diyor.name}: ${diyor.average()}")

    println("\n=== 8.1 Safe nickname length ===")
    var nickname: String? = null
    println("Nickname length: ${nickname?.length ?: 0}")

    nickname = "Shery"
    println("Nickname length: ${nickname?.length ?: 0}")

    println("\n=== 8.2 String descriptions ===")
    println(describeStringExplicit(null))
    println(describeStringExplicit(""))
    println(describeStringExplicit("Kotlin"))

    println(describeStringElvis(null))
    println(describeStringElvis(""))
    println(describeStringElvis("Kotlin"))

    println("\n=== 8.3 First valid reading ===")
    val readings: List<String?> = listOf(
        null,
        null,
        "23.5",
        "19.1",
        null
    )
    println(readings.firstOrNull { it != null } ?: "No data")

    println("\n=== 9.1 Naming conventions ===")
    println("Variable: userName")
    println("Constant: MAX_RETRIES")
    println("Function: ${getUserName()}")
    println("Class: Circle")
    println("Constant: PI = $PI")
    println("Variable: isLoggedIn")
    println("Constant: DEFAULT_TIMEOUT = $DEFAULT_TIMEOUT")
}
