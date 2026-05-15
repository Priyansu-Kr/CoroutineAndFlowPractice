package com.example.testapplication.Coroutines

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

//In coroutines:
//launch {
//    throw ArithmeticException()
//}

//What happens depends on: which coroutine builder you used /whether it has a parent /whether exception was consumed /whether supervision is used
//Builder	         Behavior
//launch  ->	     automatically propagates exception
//async	  ->         stores exception inside Deferred


//Structured concurrency rule: If child fails → parent fails.
//Exception travels upward until root handles it. {Child -> Parent -> Grandparent -> Root}

/*

fun main() = runBlocking {
    launch {
        throw ArithmeticException()
    }
    println("This may not print")
}

*/

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

//CoroutineExceptionHandler - Used for uncaught exceptions.
//works only for  - root launch{}, supervised children ,NOT normal child coroutines.

/*

val handler = CoroutineExceptionHandler { _, exception ->
    println("Caught: $exception")
}

GlobalScope.launch(handler) {
    throw ArithmeticException()
}

*/

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

//Supervisor Jov/Scope - failure of child task doesn't propagate to other siblings or parent
//Even in Supervision parent cancellation STILL goes downward
//here Second child survives.

/*

val supervisor = SupervisorJob()

val scope = CoroutineScope(supervisor)

scope.launch {
    throw ArithmeticException()
}

scope.launch {
    delay(Long.MAX_VALUE)
    println("Still running")
}

*/