package com.example.countriesapplication

data class CountryResponse(
    val name: Name,
    val flags: Flags
)

data class Name(
    val common: String
)

data class Flags(
    val png: String
)

