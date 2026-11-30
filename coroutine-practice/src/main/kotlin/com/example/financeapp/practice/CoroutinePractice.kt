package com.example.financeapp.practice

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield
import java.io.IOException
import kotlin.time.measureTime

fun main(args: Array<String>) {
    runBlocking {
        when (args.singleOrNull()) {
            "demo" -> delayDemo()
            "1" -> exercise1()
            "2" -> exercise2()
            "3" -> exercise3()
            "4" -> exercise4()
            "5" -> exercise5()
            "6" -> exercise6()
            "7" -> exercise7()
            "8" -> exercise8()
            else -> println("Передайте demo или номер консольного задания от 1 до 8.")
        }
    }
}

private suspend fun delayDemo(): Unit = coroutineScope {
    launch {
        println("Запрос начался")
        delay(600)
        println("Запрос завершился")
    }
    launch {
        delay(200)
        println("Другая корутина выполнилась во время ожидания")
    }
}

private suspend fun exercise1() {
    println("Начало")
    val balance = loadBalance()
    println("Баланс: $balance ₽")
    println("Готово")
}

private suspend fun loadBalance(): Int = loadIncome() - loadExpenses()

private suspend fun exercise2(): Unit = coroutineScope {
    val job = launch {
        val income = loadIncome()
        println("Доход: $income ₽")
    }
    println("Запрос запущен")
    job.join()
    println("Все задачи завершены")
}

private suspend fun exercise3() {
    val sequentialTime = measureTime {
        val balance = loadIncome() - loadExpenses()
        println("Баланс: $balance ₽")
    }
    println("Последовательно: $sequentialTime")

    val concurrentTime = measureTime {
        coroutineScope {
            val incomeDeferred = async { loadIncome() }
            val expensesDeferred = async { loadExpenses() }
            val balance = incomeDeferred.await() - expensesDeferred.await()
            println("Баланс: $balance ₽")
        }
    }
    println("Конкурентно: $concurrentTime")
}

private suspend fun exercise4() {
    println("Поток вызывающего кода: ${Thread.currentThread().name}")
    val balance = withContext(Dispatchers.IO) {
        readCachedBalance()
    }
    println("Поток после возврата: ${Thread.currentThread().name}")
    println("Баланс из кеша: $balance ₽")
}

private suspend fun exercise5(): Unit = coroutineScope {
    val job = launch {
        try {
            repeat(5) { step ->
                delay(200)
                println("Шаг ${step + 1}")
            }
        } finally {
            println("Ресурс освобождён")
        }
    }
    delay(450)
    job.cancelAndJoin()
    println("Отмена завершена")
}

private suspend fun exercise6() {
    val fastResult = withTimeoutOrNull(300) {
        loadOperations(shouldFail = false)
    }
    if (fastResult == null) {
        println("300 мс. Время ожидания истекло.")
    } else {
        println("300 мс. Загружено операций: ${fastResult.size}.")
    }

    val slowResult = withTimeoutOrNull(1_200) {
        loadOperations(shouldFail = false)
    }
    if (slowResult == null) {
        println("1200 мс. Время ожидания истекло.")
    } else {
        println("1200 мс. Загружено операций: ${slowResult.size}.")
    }

    val retriedItems = try {
        loadOperations(shouldFail = true)
    } catch (error: IOException) {
        println("Ошибка: ${error.message}")
        loadOperations(shouldFail = false)
    }
    println("После повтора загружено операций: ${retriedItems.size}.")
}

private suspend fun exercise7() {
    val updates = operationUpdates()
    updates.collect { println(it) }
    updates
        .filter { it.amount < 0 }
        .map { "${it.title} — ${-it.amount} ₽" }
        .collect { println(it) }
}

private suspend fun exercise8(): Unit = coroutineScope {
    val state = MutableStateFlow("Ожидание")
    val updates = state.asStateFlow()
    launch {
        updates.take(3).collect { println(it) }
    }
    yield()
    state.value = "Загрузка"
    val items = loadOperations(false)
    state.value = "Загружено: ${items.size}"
}

private suspend fun loadIncome(): Int {
    delay(600)
    return 4_000
}

private suspend fun loadExpenses(): Int {
    delay(900)
    return 900
}

private fun readCachedBalance(): Int {
    println("Поток чтения кеша: ${Thread.currentThread().name}")
    // Имитируем блокирующий API чтения с диска.
    Thread.sleep(400)
    return 3_100
}

private data class Operation(val title: String, val amount: Int)

private val operations = listOf(
    Operation("Подработка", 4_000),
    Operation("Продукты", -650),
    Operation("Кофе", -250),
)

private suspend fun loadOperations(shouldFail: Boolean): List<Operation> {
    delay(600)
    if (shouldFail) throw IOException("Учебная ошибка загрузки")
    return operations
}

private fun operationUpdates() = flow {
    println("Источник запущен")
    for (operation in operations) {
        delay(200)
        emit(operation)
    }
}
