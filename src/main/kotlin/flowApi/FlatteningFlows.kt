package com.example.testapplication.flowApi

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flattenConcat
import kotlinx.coroutines.flow.flattenMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking

// flattening flows is required because it is quite easy to get into a situation where each value triggers a request for another sequence of values.
//example
//Then we will end up with a flow of flows (Flow<Flow<String>>) that needs to be flattened into a single flow for further processing.
fun requestFlow(i: Int): Flow<String> = flow {
    emit("$i: First")
    delay(500) // wait 500 ms
    emit("$i: Second")
}

fun main()= runBlocking<Unit> {
//    (1..3).asFlow().map { requestFlow(it) }
//     flatMapConcat()
//     flatMapMerge()
       flatMapLatest()
}



//flatMapConcat - They wait for the inner flow to complete before starting to collect the next one
//flattenConcat - used when you already have Flow<Flow<T>>
//flatMapConcat = Map + flattenConcat   i.e      .map { requestFlow(it) }
//                                               .flattenConcat()

suspend fun flatMapConcat() {
    val startTime = System.currentTimeMillis() // remember the start time
    (1..3).asFlow().onEach { delay(100) } // emit a number every 100 ms
        .flatMapConcat { requestFlow(it) }
        .collect { value -> // collect and print
            println("$value at ${System.currentTimeMillis() - startTime} ms from start")
        }

//    flattenConcat()
}

//Output
//1: First at 130 ms from start
//1: Second at 639 ms from start
//2: First at 740 ms from start
//2: Second at 1240 ms from start
//3: First at 1341 ms from start
//3: Second at 1841 ms from start


val flowOfFlowsConcat = flowOf(

    requestFlow(1),

    requestFlow(2),

    requestFlow(3)
)

suspend fun flattenConcat(){
    flowOfFlowsConcat
        .flattenConcat()
        .collect {
            println(it)
        }
}
//output
//1: First
//1: Second
//2: First
//2: Second
//3: First
//3: Second

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

//flatMapMerge->concurrently collect all the incoming flows and merge their values into a single flow so that values are emitted as soon as possible.
//“Start all inner flows concurrently and merge their outputs.”,it DOES NOT wait for previous inner flow to finish.
//flatMapMerge calls block sequentially but collects flows concurrently

//flattenMerge - used when you already have Flow<Flow<T>>
//flatMapMerge = Map + flattenMerge   i.e        .map { requestFlow(it) }
//                                               .flattenMerge()


suspend fun flatMapMerge()  {
    val startTime = System.currentTimeMillis() // remember the start time
    (1..3).asFlow().onEach { delay(100) } // a number every 100 ms
        .flatMapMerge { requestFlow(it) }
        .collect { value -> // collect and print
            println("flatmapMerge --- $value at ${System.currentTimeMillis() - startTime} ms from start")
        }
}

//Output
//1: First at 136 ms from start
//2: First at 231 ms from start
//3: First at 333 ms from start
//1: Second at 639 ms from start
//2: Second at 732 ms from start
//3: Second at 833 ms from start


val flowOfFlowsMerge = flowOf(

    requestFlow(1),

    requestFlow(2),

    requestFlow(3)
)

suspend fun flattenMerge() {
    flowOfFlowsMerge
        .flattenMerge()
        .collect {
            println(it)
        }
}

//Output
//1: First
//2: First
//3: First
//1: Second
//2: Second
//3: Second

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

//flatMapLatest - Whenever a new value comes, cancel previous inner flow, and switch to latest flow.

suspend fun flatMapLatest(){
    val startTime = System.currentTimeMillis() // remember the start time
    (1..3).asFlow().onEach { delay(100) } // a number every 100 ms
        .flatMapLatest { requestFlow(it) }
        .collect { value -> // collect and print
            println("$value at ${System.currentTimeMillis() - startTime} ms from start")
        }
}


//Output
//1: First at 150 ms from start
//2: First at 253 ms from start
//3: First at 355 ms from start
//3: Second at 855 ms from start


//final understanding -  concat-Queue,merge-Parallel,Latest-cancelPrevious