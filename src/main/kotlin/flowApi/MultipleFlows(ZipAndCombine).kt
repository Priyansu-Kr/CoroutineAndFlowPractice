package com.example.testapplication.flowApi

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.zip
import kotlinx.coroutines.runBlocking


//Zip works pair-by-pair.
//If one flow ends: zip stops completely Extra elements are ignored.
//So zip() Output Speed Controlled by: slower flow because pair needs BOTH values.

/*
fun main() = runBlocking<Unit> {

    val nums = (1..3).asFlow() // numbers 1..3
    val strs = flowOf("one", "two", "three") // strings
    nums.zip(strs) { a, b -> "$a -> $b" } // compose a single string
        .collect { println(it) } // collect and print
}
*/

//output
//1 -> one
//2 -> two
//3 -> three

// combine operator -latest value from each flow
//Whenever ANY flow emits: recompute using latest values , ANY new emission triggers recombination.

fun main() = runBlocking<Unit> {

    val nums = (1..3).asFlow().onEach { delay(300) } // numbers 1..3 every 300 ms
    val strs = flowOf("one", "two", "three").onEach { delay(400) } // strings every 400 ms
    val startTime = System.currentTimeMillis() // remember the start time
    nums.combine(strs) { a, b -> "$a -> $b" } // compose a single string with "combine"
        .collect { value -> // collect and print
            println("$value at ${System.currentTimeMillis() - startTime} ms from start")
        }
}

//output
//1 -> one at 445 ms from start
//2 -> one at 638 ms from start
//2 -> two at 852 ms from start
//3 -> two at 939 ms from start
//3 -> three at 1253 ms from start