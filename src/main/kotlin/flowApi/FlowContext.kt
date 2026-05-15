package com.example.testapplication.Flow

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking

fun simple() = flow {
    println(Thread.currentThread().name)
    emit(1)
}
// flow executes in the coroutine context of the collector by default
fun main() = runBlocking {
    simple().collect {
        println(Thread.currentThread().name)
    }
}


// we should never do the emission from other coroutine context like doing withContext in emission . i.e emission must happen in the same context.
//Flow started in Context A
//↓
//emit happens in Context B
//wrong way
/*
flow {
    withContext(Dispatchers.Default) {
        emit(1)
    }
}
*/

// we should use the .flowOn() does NOT switch context inside same coroutine. Instead, it creates TWO coroutines internally.
//flowOn() changes the context of the UPSTREAM flow, not the collector.
//Think like this:
//Coroutine 1 (Default Dispatcher)
//emit(1)
//↓
//channel
//↓
//Coroutine 2 (Main)
//collect()
//So:
//emission is fully happening in one coroutine
//collection is fully happening in another coroutine
//No rule broken.
//right way
/*
flow {
    emit(1)
}.flowOn(Dispatchers.Default)
*/