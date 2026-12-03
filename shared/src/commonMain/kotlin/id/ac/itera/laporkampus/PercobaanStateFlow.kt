package id.ac.itera.laporkampus

import kotlinx.coroutines.flow.MutableStateFlow

fun percobaanStateFlow() {
    val state = MutableStateFlow("Awal")

    println(state.value)

    state.value = "Error"
    println(state.value)

    state.value = "Loading"
    println(state.value)

    state.value = "Success"
    println(state.value)
}