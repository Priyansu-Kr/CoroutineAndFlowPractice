package com.example.testapplication.flowApi

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

fun simpleFun(): Flow<Int> = flow {
    for (i in 1..3) {
        println("Emitting $i")
        emit(i) // emit next value
    }
}


fun main() = runBlocking<Unit> {
//    collectorTryAndCatch()
    everythingCaught()

}

//Collector try and catch
suspend fun collectorTryAndCatch(){
    try {
        simpleFun().collect { value ->
            println(value)
            check(value <= 1) { "Collected $value" }  //check ->Throws an IllegalStateException with the result of calling lazyMessage if the value is false.
        }
    } catch (e: Throwable) {
        println("Caught $e")
    }
}

//Output

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

// Everything is Caught
fun simple1(): Flow<String> =
    flow {
        for (i in 1..3) {
            println("Emitting $i")
            emit(i) // emit next value
        }
    }
        .map { value ->
            check(value <= 1) { "Crashed on $value" }
            "string $value"
        }

suspend fun everythingCaught(){
    try {
        simple1().collect { value -> println(value) }
    } catch (e: Throwable) {
        println("Caught $e")
    }
}
//Output
//Emitting 1
//string 1
//Emitting 2
//Caught java.lang.IllegalStateException: Crashed on 2

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

//catch only catches UPSTREAM exceptions.
//imperative finally() block
//For the declarative approach, flow has onCompletion intermediate operator that is invoked when the flow has completely collected.
/*
fun simple(): Flow<Int> = (1..3).asFlow()

fun main() = runBlocking<Unit> {
    simple()
        .onCompletion { println("Done") }
        .collect { value -> println(value) }
}
*/

//By replacing collect with launchIn we can launch a collection of the flow in a separate coroutine, so that execution of further code immediately continues:
/*
Real Usage:-

viewModel.flow
    .onEach {
        render(it)
    }
    .launchIn(lifecycleScope)

*/


/*
Cancellation Example

flow.collect {
    if(it == 3)
        cancel()
}

cancellable()

Some flows don't check cancellation automatically.
Use:
flow.cancellable()
Adds cancellation checks.

*/