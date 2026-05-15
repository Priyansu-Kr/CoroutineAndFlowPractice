package com.example.testapplication.Flow
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.system.*

// here the emission and collection happening sequential way therefore taking aroun 1200ms
/*
fun simple1(): Flow<Int> = flow {
    for (i in 1..3) {
        delay(100)
        emit(i)
    }
}

fun main() = runBlocking<Unit> {
    val time = measureTimeMillis {
        simple1().collect { value ->
            delay(300) // pretend we are processing it for 300 ms
            println(value)
        }
    }
    println("Collected in $time ms")
}

*/

//With Buffer it is not waiting for collector to collect it is emitting concurrently , therefore taking around 1000 ms

fun simple2(): Flow<Int> = flow {
    for (i in 1..3) {
        delay(100) // pretend we are asynchronously waiting 100 ms
        emit(i) // emit next value
    }
}

fun main() = runBlocking<Unit> {
    val time = measureTimeMillis {
        simple2()
            .buffer() // buffer emissions, don't wait
            .collect { value ->
                delay(300) // pretend we are processing it for 300 ms
                println(value)
            }
    }
    println("Collected in $time ms")
}