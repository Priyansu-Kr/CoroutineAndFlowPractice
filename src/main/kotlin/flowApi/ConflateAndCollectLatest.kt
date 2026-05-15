package com.example.testapplication.flowApi

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.system.*

//“If collector is slow, skip old values and keep only latest value.”
//“If collector is busy, don't keep all old values.
//Just keep latest value.”
// Intermediate values skipped
// Producer: 1 -> 2 -> 3
// Consumer: 1 -------> 3
/*
fun simple(): Flow<Int> = flow {
    for (i in 1..3) {
        delay(100) // pretend we are asynchronously waiting 100 ms
        emit(i) // emit next value
    }
}

fun main() = runBlocking<Unit> {
    val time = measureTimeMillis {
        simple()
            .conflate() // conflate emissions, don't process each one
            .collect { value ->
                delay(300) // pretend we are processing it for 300 ms
                println(value)
            }
    }
    println("Collected in $time ms")
}
*/

//output
// 1
// 3
// Collected in 749 ms

//collect latest - If a new value arrives, cancel current processing and start processing latest value.

fun simple(): Flow<Int> = flow {
    for (i in 1..3) {
        delay(100) // pretend we are asynchronously waiting 100 ms
        emit(i) // emit next value
    }
}

fun main() = runBlocking<Unit> {
    val time = measureTimeMillis {
        simple()
            .collectLatest { value -> // cancel & restart on the latest value
                println("Collecting $value")
                delay(300) // pretend we are processing it for 300 ms
                println("Done $value")
            }
    }
    println("Collected in $time ms")
}


//output
//Collecting 1
//Collecting 2
//Collecting 3
//Done 3
//Collected in 666 ms