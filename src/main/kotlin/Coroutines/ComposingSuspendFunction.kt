package com.example.testapplication.Coroutines

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
// if lazily started then it should be started first with start() then only await() should be called .
    val one = async(start = CoroutineStart.LAZY) {
        delay(1000)
        10
    }

    val two = async(start = CoroutineStart.LAZY) {
        delay(1000)
        20
    }

    println("Starting")

    one.start()
    two.start()

    println(one.await() + two.await())
}

