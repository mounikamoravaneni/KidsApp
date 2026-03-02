package com.wingspan.kidsapp.utils

sealed interface HomeUiEvent {

    data class ShowToast(val message: String) : HomeUiEvent

    object NavigateToCalendar : HomeUiEvent

    object KidAdded : HomeUiEvent
}