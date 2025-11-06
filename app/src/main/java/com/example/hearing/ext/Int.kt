package com.example.hearing.ext

fun Int.intToDigitIntArray(): Result<IntArray> {
    val charArr = this.toString().toCharArray()
    val intArr = IntArray(3)

    return runCatching {
        if(charArr.size != 3) {
            Result.failure<Exception>(Exception("Input integer is not a three-digit number"))
        }

        charArr.forEachIndexed { index, value ->
            intArr[index] = value.digitToInt()
        }

        Result.success(intArr)
    }.onFailure { e ->
        Result.failure<Exception>(Exception(e))
    }.getOrDefault(Result.failure(Exception("Unable to convert integer to digit array")))
}