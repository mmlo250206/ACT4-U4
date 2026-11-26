package com.example.music_app4e

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.example.music_app4e.model.PeliculaFavorita
import kotlinx.coroutines.launch

class FavoritesActivity : AppCompatActivity() {

    private lateinit var bottomNavigation : BottomNavigationView

    private lateinit var auth : FirebaseAuth
    private lateinit var credentialManager : CredentialManager
    private lateinit var tvEstado : TextView
    private lateinit var gridFavoritos : GridLayout
    private lateinit var dbHelper : DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_favorites)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        bottomNavigation = findViewById(R.id.bottomNavigation)
        tvEstado = findViewById(R.id.tvEstado)
        gridFavoritos = findViewById(R.id.gridFavoritos)
        dbHelper = DatabaseHelper(this)

        auth = FirebaseAuth.getInstance()
        credentialManager = CredentialManager.create(this)

        menuNavegacion()
        consultarFavoritos()

    }

    // Actualización inmediata de la pantalla
    // (se vuelve a consultar al regresar, por si quitaste una película desde Detalles)
    override fun onResume() {
        super.onResume()
        consultarFavoritos()
    }

    // MÉTODO PARA USAR EL MENÚ DE NAVEGACIÓN
    private fun menuNavegacion(){

        // Indicar cual es el item seleccionado
        bottomNavigation.selectedItemId = R.id.nav_favoritos

        // Indicar cual es el item al que se va a ir el usuario
        bottomNavigation.setOnItemSelectedListener { item ->

            when(item.itemId){

                R.id.nav_inicio -> {
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    true
                }

                R.id.nav_favoritos -> {
                    true
                }

                R.id.nav_salir -> {
                    cerrarSesionGoogle()
                    true
                }

                else -> false

            }

        }

    }

    // MÉTODO PARA CERRAR SESIÓN
    private fun cerrarSesionGoogle(){

        auth.signOut()

        lifecycleScope.launch {

            try {

                credentialManager.clearCredentialState(
                    androidx.credentials.ClearCredentialStateRequest()
                )

            }catch (e: Exception){
                Toast.makeText(this@FavoritesActivity, "Error al cerrar sesión", Toast.LENGTH_SHORT).show()
            }

            val intent = Intent(this@FavoritesActivity, MainActivity::class.java)

            // Indicar que se borre toda la info y la aplicación comience desde cero
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)

        }

    }

    // MÉTODO PARA MOSTRAR LAS PELÍCULAS FAVORITAS
    private fun mostrarPeliculasFavoritas( favoritas : List<PeliculaFavorita> ){

        for(pelicula in favoritas){

            val vistaPelicula = layoutInflater.inflate(
                R.layout.item_pelicula_favorita,
                gridFavoritos,
                false
            )

            val imagen = vistaPelicula.findViewById<ImageView>(R.id.imgFavoritoPelicula)

            Glide.with(this)
                .load(pelicula.imagen)
                .centerCrop()
                .into(imagen)

            // PASAR INFORMACIÓN A LA PANTALLA DE DETALLES
            vistaPelicula.setOnClickListener {

                val intent = Intent(this, DetailsActivity::class.java)

                intent.putExtra("ID_PELICULA", pelicula.peliculaId)
                intent.putExtra("NOMBRE_PELICULA", pelicula.nombrePelicula)
                intent.putExtra("DIRECTOR_PELICULA", pelicula.director)
                intent.putExtra("GENERO_PELICULA", pelicula.genero)
                intent.putExtra("FECHA_PELICULA", pelicula.fecha)
                intent.putExtra("SINOPSIS_PELICULA", pelicula.sinopsis)
                intent.putExtra("IMAGEN_PELICULA", pelicula.imagen)

                startActivity(intent)

            }

            gridFavoritos.addView(vistaPelicula)

        }

    }

    // MÉTODO DE CONSULTA DE INFORMACIÓN
    private fun consultarFavoritos(){

        val favoritas = dbHelper.obtenerPeliculasFavoritas()

        // Eliminar las vistas repetidas
        gridFavoritos.removeAllViews()

        if(favoritas.isEmpty()){

            tvEstado.text = "No tienes favoritos, agrega uno :("
            tvEstado.visibility = View.VISIBLE

        }else{
            tvEstado.visibility = View.GONE
            mostrarPeliculasFavoritas(favoritas)
        }

    }

}
