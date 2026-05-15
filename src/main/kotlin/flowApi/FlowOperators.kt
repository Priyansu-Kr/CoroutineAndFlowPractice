package com.example.testapplication.Flow

import jdk.jfr.internal.OldObjectSample.emit
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.reduce
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.runBlocking

// flow is sequential by default each item goes through all operators before next item starts

suspend fun performRequest(id: Int): String {
    delay(1000)
    return "Response $id"
}

fun main() = runBlocking {
    //Flow Map Supports Suspend Functions - intermediate flow operator
    mapFun()
    filterFun()
    transformFun()
    takeFun()
}

suspend fun mapFun(){
    (1..3).asFlow()
        .map {
            performRequest(it)
        }
        .collect {
            println(it)
        }
}

suspend fun filterFun(){
    (1..8).asFlow()
        .filter {
            it % 2 == 0
        }
        .collect {
            println(it)
        }
}

// transform operator can emit multiple items at once whereas the map operator can emit only a single value at a time
suspend fun transformFun(){
    (1..3).asFlow()
        .transform {
            emit("Before $it")
            emit(it * 10)
            emit("After $it")
        }
        .collect {
            println(it)
        }
}

// size limiting operator - take()
suspend fun takeFun(){
    fun numbers() = flow {
        try {
            emit(1)
            emit(2)
            emit(3)
            emit(4)
        } finally {
            println("Finally Called ")
        }
    }

    numbers()
        .take(2)
        .collect {
            println(it)
        }
}


/*
     //terminal operators are suspending function
     terminal operators:-
     collect() - receive all values
     toList() - convert flow to List
     first() - get first Value
     single() - expect exactly one value
     reduce() - combine values
     fold() - reduce with initial values

*/

suspend fun terminalFun(){
    val sum = (1..5).asFlow()
        .map { it * it }
        .reduce { a, b -> a + b }
    println(sum)
}