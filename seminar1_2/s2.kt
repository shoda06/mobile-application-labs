// 10. Extension functions

fun String.shout(): String = this.uppercase() + "!!!"

fun Int.isPrime(): Boolean {
    if (this < 2) return false

    for (divisor in 2 until this) {
        if (this % divisor == 0) return false
    }

    return true
}


// 11. Scope functions

class Book(
    var title: String = "",
    var author: String = "",
    var pages: Int = 0
) {
    override fun toString(): String =
        "Book(title=\"$title\", author=\"$author\", pages=$pages)"
}


// 12. Lambda with receiver

fun buildGreeting(action: StringBuilder.() -> Unit): String =
    StringBuilder().apply(action).toString()


// 13. Abstract classes

abstract class AbstractShape {
    abstract fun area(): Double

    fun describe(): String =
        "This shape has an area of ${area()}"
}

class AbstractCircle(val radius: Double) : AbstractShape() {
    override fun area(): Double =
        kotlin.math.PI * radius * radius
}

class AbstractRectangle(
    val width: Double,
    val height: Double
) : AbstractShape() {
    override fun area(): Double =
        width * height
}


// 13.2 Interface version

interface Shape {
    fun area(): Double

    fun describe(): String =
        "This shape has an area of ${area()}"
}

class Circle(val radius: Double) : Shape {
    override fun area(): Double =
        kotlin.math.PI * radius * radius
}

class Rectangle(
    val width: Double,
    val height: Double
) : Shape {
    override fun area(): Double =
        width * height
}


// 14. Objects

object AppConfig {
    val appName = "GradeBook"
    var isDebug = false

    fun toggleDebug() {
        isDebug = !isDebug
    }
}

class User private constructor(val name: String) {
    companion object {
        fun create(name: String): User = User(name)
    }
}


// 15. Open classes

open class Vehicle(
    val make: String,
    val model: String
) {
    open fun honk(): String = "Beep!"
}

class Car(
    make: String,
    model: String,
    val numberOfDoors: Int
) : Vehicle(make, model) {
    override fun honk(): String = "Honk honk!"
}


fun main() {
    println("=== 10.1 String.shout ===")
    println("hello".shout())
    println("kotlin is fun".shout())

    println("\n=== 10.2 Int.isPrime ===")
    for (number in 2..20) {
        if (number.isPrime()) {
            println(number)
        }
    }

    println("\n=== 11.1 Safe print with let ===")
    var maybeName: String? = "Amin"
    maybeName?.let { name ->
        println(name.uppercase())
    }

    println("\n=== 11.2 Configure with apply ===")
    val configuredBook = Book().apply {
        title = "Kotlin in Action"
        author = "Dmitry Jemerov"
        pages = 360
    }
    println(configuredBook)

    println("\n=== 11.3 Log creation with also ===")
    val createdBook = Book(
        title = "Atomic Habits",
        author = "James Clear",
        pages = 320
    ).also { book ->
        println("Created book: ${book.title}")
    }
    println(createdBook)

    println("\n=== 11.4 let, apply, and also ===")

    val letBook = Book(
        title = "Sample",
        author = "Someone"
    ).let { book ->
        book.pages = 400
        book
    }
    println(letBook.title)

    val applyBook = Book(
        title = "Sample",
        author = "Someone"
    ).apply {
        pages = 400
    }
    println(applyBook.title)

    val alsoBook = Book(
        title = "Sample",
        author = "Someone",
        pages = 400
    ).also { book ->
        println(book.title)
    }

    // apply reads best here because it is made for object configuration.
    println("also assignment: ${alsoBook.title}")

    println("\n=== 12.1 Lambda with receiver ===")
    val greeting = buildGreeting {
        append("Hello, ")
        append("class! ")
        append("Welcome to Kotlin.")
    }
    println(greeting)

    println("\n=== 13.1 Abstract shape hierarchy ===")
    val abstractCircle = AbstractCircle(2.0)
    val abstractRectangle = AbstractRectangle(3.0, 4.0)
    println(abstractCircle.describe())
    println(abstractRectangle.describe())

    println("\n=== 13.2 Interface shape hierarchy ===")
    val circle = Circle(2.0)
    val rectangle = Rectangle(3.0, 4.0)
    println(circle.describe())
    println(rectangle.describe())

    // Interfaces cannot hold constructor state or a backing field.
    // They allow a class to implement multiple interfaces.

    println("\n=== 14.1 AppConfig singleton ===")
    println(AppConfig.appName)
    println("Debug before: ${AppConfig.isDebug}")
    AppConfig.toggleDebug()
    println("Debug after: ${AppConfig.isDebug}")

    println("\n=== 14.2 Companion object factory ===")
    val user = User.create("Amin")
    println(user.name)

    println("\n=== 15.1 Vehicle and Car ===")
    val car = Car(
        make = "Chevrolet",
        model = "Cobalt",
        numberOfDoors = 4
    )
    println("${car.make} ${car.model}: ${car.honk()}")
}
