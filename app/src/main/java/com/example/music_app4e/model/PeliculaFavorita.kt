package com.example.music_app4e.model

//MODELO PARA LAS PELICULAS GUARDADAS EN LA TABLA DE FAVORITOS
data class PeliculaFavorita(

    val peliculaId : Long,
    val nombrePelicula : String,
    val director : String,
    val genero : String,
    val fecha : String,
    val sinopsis : String,
    val imagen : String

)
