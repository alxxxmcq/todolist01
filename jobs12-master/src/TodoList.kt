import java.io.File
import java.time.LocalDate

enum class Priority { HIGH, MEDIUM, LOW }

data class Task(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val priority: Priority,
    val dueDate: String,
    val isCompleted: Boolean = false,
    val createdAt: String
)

class TaskManager {
    private val tasks = mutableListOf<Task>()
    private val file = File("tasks.txt")
    private var nextId = 1

    init { loadTasks() }

    fun addTask(title: String, description: String, category: String, priority: Priority, dueDate: String) {
        tasks.add(Task(nextId++, title, description, category, priority, dueDate, false, LocalDate.now().toString()))
        saveTasks()
    }

    fun deleteTask(id: Int) {
        tasks.removeAll { it.id == id }
        saveTasks()
    }

    fun completeTask(id: Int) {
        tasks.find { it.id == id }?.let {
            tasks[tasks.indexOf(it)] = it.copy(isCompleted = true)
            saveTasks()
        }
    }

    fun showAll() = tasks.forEach(::printTask)

    fun search(title: String? = null, category: String? = null, priority: Priority? = null) {
        tasks.filter {
            (title == null || it.title.contains(title, true)) &&
                    (category == null || it.category.equals(category, true)) &&
                    (priority == null || it.priority == priority)
        }.forEach(::printTask)
    }

    fun showStats() {
        println("Всего: ${tasks.size}")
        println("Выполнено: ${tasks.count { it.isCompleted }}")
        Priority.entries.forEach { p ->
            println("$p: ${tasks.count { it.priority == p }}")
        }
    }

    private fun saveTasks() {
        file.writeText(tasks.joinToString("\n") {
            "${it.id}|${it.title}|${it.description}|${it.category}|${it.priority}|${it.dueDate}|${it.isCompleted}|${it.createdAt}"
        })
    }

    private fun loadTasks() {
        if (file.exists()) {
            file.readLines().forEach { line ->
                val parts = line.split("|")
                if (parts.size == 8) {
                    val task = Task(
                        parts[0].toInt(), parts[1], parts[2], parts[3],
                        Priority.valueOf(parts[4]), parts[5], parts[6].toBoolean(), parts[7]
                    )
                    tasks.add(task)
                    if (task.id >= nextId) nextId = task.id + 1
                }
            }
        }
    }

    private fun printTask(task: Task) {
        println("${task.id}. [${if (task.isCompleted) "✓" else " "}] ${task.title} (${task.priority})")
    }
}

fun main() {
    val tm = TaskManager()
    val scanner = java.util.Scanner(System.`in`)

    while (true) {
        println(
            """
            === TO-DO LIST ===
            1. Все задачи
            2. Добавить
            3. Найти
            4. Выполнить
            5. Удалить
            6. Статистика
            0. Выход
            """.trimIndent()
        )

        when (scanner.nextLine()) {
            "1" -> tm.showAll()
            "2" -> {
                print("Название: "); val title = scanner.nextLine()
                print("Описание: "); val desc = scanner.nextLine()
                print("Категория: "); val cat = scanner.nextLine()
                val priority = try { Priority.valueOf(scanner.nextLine().uppercase()) } catch (e: Exception) { Priority.MEDIUM }
                print("Срок: "); val due = scanner.nextLine()
                tm.addTask(title, desc, cat, priority, due)
            }
            "3" -> {
                print("Название: "); val t = scanner.nextLine().takeIf { it.isNotBlank() }
                print("Категория: "); val c = scanner.nextLine().takeIf { it.isNotBlank() }
                val p = try { Priority.valueOf(scanner.nextLine().uppercase()) } catch (e: Exception) { null }
                tm.search(t, c, p)
            }
            "4" -> { print("ID: "); tm.completeTask(scanner.nextLine().toIntOrNull() ?: 0) }
            "5" -> { print("ID: "); tm.deleteTask(scanner.nextLine().toIntOrNull() ?: 0) }
            "6" -> tm.showStats()
            "0" -> return
        }
    }
}