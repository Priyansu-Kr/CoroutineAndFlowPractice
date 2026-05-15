package com.example.testapplication.FlowApi

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

//simple example flow{} - flow builder
//flowOf builder defines a flow theat emits a fixed set of values
//various collection can be converted to flows by the extension function .asFlow()
//channelFlow - Multiple coroutines emitting
//callbackFlow - Converts CallbackApi to Flow in android important

/*
fun simple(): Flow<Int> = flow { // flow builder
    for (i in 1..3) {
        delay(100)
        emit(i)
    }
}

fun main() = runBlocking<Unit> {

    launch {
        for (k in 1..3) {
            println("I'm not blocked $k")
            delay(100)
        }
    }
    // Collect the flow
    simple().collect { value -> println(value) }
}
*/

/*
fun simple(): Flow<Int> = flow {
    println("Flow started")
    for (i in 1..3) {
        delay(100)
        emit(i)
    }
}

fun main() = runBlocking<Unit> {
    println("Calling simple function...")
    val flow = simple()
    println("Calling collect...")
    flow.collect { value -> println(value) }
    println("Calling collect again...")
    flow.collect { value -> println(value) }
}

*/

//asFlow extension function to convert collection

/*
fun main() = runBlocking<Unit> {
    // Convert an integer range to a flow
    (1..3).asFlow().collect { value -> println(value) }
}
*/


//flowOf() - > used  for set of fixed values

/*
val flow = flowOf(1, 2, 3, 4)
flow.collect {
    println(it)
}
*/


//channel Flow - many coroutines can produce values simultaneously
// flow -> emit() whereas channelFlow -> send()
/*
fun main() = runBlocking {

    val flow = channelFlow {

        launch {
            send("From coroutine 1")
        }

        launch {
            send("From coroutine 2")
        }
    }

    flow.collect {
        println(it)
    }
}
 */

// callbackFlow
// trySend -> Send Value Safely
// awaitClose - > cleanUp

/*
    fun callbackExample() = callbackFlow {

    val thread = Thread {

        for (i in 1..5) {
            Thread.sleep(1000)
            trySend(i)
        }
    }

    thread.start()

    awaitClose {
        println("Flow closed")
    }
}

runBlocking {

    callbackExample().collect {
        println(it)
    }
}
*/


////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

/*

1.flowOf()

When you write:
flowOf("one", "two", "three")

Kotlin internally does something similar to:
flow {
    emit("one")
    emit("two")
    emit("three")
}
So flowOf() is just a shortcut.


2. asFlow()

When you write:
(1..3).asFlow()

Internally it behaves roughly like:
flow {
    for(i in 1..3) {
        emit(i)
    }
}

Again:
emit is happening internally
So These Are Equivalent
*/