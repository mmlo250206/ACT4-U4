package com.example.music_app4e

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide

class DetailsActivity : AppCompatActivity() {

    companion object{
        //Datos de la notificación
        private const val CANAL_ID = "canal_general"
        private const val NOTIFICACION_ID = 1
        private const val CODIGO_PERMISO = 100
    }

    private lateinit var imgPosterDetalle : ImageView
    private lateinit var tvNombrePeliculaDetalle : TextView
    private lateinit var tvDirectorDetalle : TextView
    private lateinit var tvPeliculaDetalle : TextView
    private lateinit var tvSinopsisDetalle : TextView
    private lateinit var btnFavorito : ImageButton

    private var peliculaFavorita = false

    private lateinit var dbHelper : DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_details)


        imgPosterDetalle = findViewById(R.id.imgPosterDetalle)
        tvNombrePeliculaDetalle = findViewById(R.id.tvNombrePeliculaDetalle)
        tvDirectorDetalle = findViewById(R.id.tvDirectorDetalle)
        tvPeliculaDetalle = findViewById(R.id.tvPeliculaDetalle)
        tvSinopsisDetalle = findViewById(R.id.tvSinopsisDetalle)
        btnFavorito = findViewById(R.id.btnFavorito)

        dbHelper = DatabaseHelper(this)

        mostrarInformacionPelicula()

        crearCanalNoti()
        crearCanalNoti2()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // MÉTODO PARA OBTENER LA INFORMACIÓN QUE VIENE DEL API
    private fun mostrarInformacionPelicula(){

        val idPelicula = intent.getLongExtra("ID_PELICULA", 1)
        val nombrePelicula = intent.getStringExtra("NOMBRE_PELICULA") ?: "Película desconocida"
        val director = intent.getStringExtra("DIRECTOR_PELICULA") ?: "Director desconocido"
        val genero = intent.getStringExtra("GENERO_PELICULA") ?: "Sin género"
        val fecha = intent.getStringExtra("FECHA_PELICULA") ?: "Sin fecha"
        val sinopsis = intent.getStringExtra("SINOPSIS_PELICULA") ?: "Sin sinopsis"
        val imagen = intent.getStringExtra("IMAGEN_PELICULA") ?: ""

        tvNombrePeliculaDetalle.text = nombrePelicula
        tvDirectorDetalle.text = director
        tvPeliculaDetalle.text = genero + " - " + fecha.take(10)
        tvSinopsisDetalle.text = sinopsis

        Glide.with(this)
            .load(imagen)
            .centerCrop()
            .into(imgPosterDetalle)

        // Se verifica desde la base de datos si la película es favorita
        if (idPelicula != -1L) {
            peliculaFavorita = dbHelper.existePeliculaFavorita(idPelicula)
        }
        actualizarIcono()

        // BOTÓN DE FAVORITOS: GUARDA O ELIMINA LA PELÍCULA EN LA BD
        btnFavorito.setOnClickListener {

            if (peliculaFavorita) {

                val eliminado = dbHelper.eliminarPeliculaFavorita(idPelicula)

                if (eliminado) {
                    mostrarNoti2()
                    peliculaFavorita = false
                    Toast.makeText(this, "Película $nombrePelicula eliminada de favoritos", Toast.LENGTH_SHORT).show()
                }

            } else {

                val guardado = dbHelper.guardarPeliculaFavorita(
                    idPelicula = idPelicula,
                    nombrePelicula = nombrePelicula,
                    director = director,
                    genero = genero,
                    fecha = fecha,
                    sinopsis = sinopsis,
                    imagen = imagen
                )

                if (guardado) {
                    peliculaFavorita = true
                    mostrarNoti()
                    Toast.makeText(this, "Película $nombrePelicula agregada a favoritos", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Película $nombrePelicula ya está en favoritos", Toast.LENGTH_SHORT).show()
                }
            }

            // Actualizar el ícono después de guardar o eliminar
            actualizarIcono()
        }

    }

    // MÉTODO PARA ACTUALIZAR EL ÍCONO DEL BOTÓN SEGÚN SI LA PELÍCULA ES FAVORITA
    private fun actualizarIcono(){
        if(peliculaFavorita){
            btnFavorito.setImageResource(R.drawable.favorito)
        }else{
            btnFavorito.setImageResource(R.drawable.no_favorito)
        }
    }
 //1._ este es el metodo para crear la notificación y ver los permisos
 private fun crearCanalNoti(){
     //verificar la versión de androi del disposotivo
     if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
         //Crear el canal de difucion

         val canal = NotificationChannel(
             CANAL_ID,
             "Notificaciones generales",
             NotificationManager.IMPORTANCE_DEFAULT
         )
         canal.description = "canal de notificaciones de apppelis"

         val adminNotificacion = getSystemService(NotificationManager::class.java)

         adminNotificacion.createNotificationChannel(canal)
     }
 }
    //2._ metodo para construir la notificación
    private fun  mostrarNoti(){
        //validar la versión del dispositivo
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
            ) {

           //pedir permiso al usuario nuevamente
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                CODIGO_PERMISO
            )
            Toast.makeText(this, "autoriza el permiso y vuelve a intentar", Toast.LENGTH_SHORT).show()

            return
        }
        //configurar la notificación
        val  notificacion = NotificationCompat.Builder(this, CANAL_ID)
            .setSmallIcon(R.drawable.correo)
            .setContentTitle("APP PELIS")
            .setContentText("Una peli fue guardado en la base de datos")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        //mandar la notificación
        NotificationManagerCompat
            .from(this)
            .notify(NOTIFICACION_ID,notificacion)

    }

    //.----------------------------------------------------------------

    //1._ este es el metodo para crear la notificación y ver los permisos
    private fun crearCanalNoti2(){
        //verificar la versión de androi del disposotivo
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            //Crear el canal de difucion

            val canal = NotificationChannel(
                CANAL_ID,
                "Notificaciones generales",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            canal.description = "canal de notificaciones de apppelis"

            val adminNotificacion = getSystemService(NotificationManager::class.java)

            adminNotificacion.createNotificationChannel(canal)
        }
    }
    //2._ metodo para construir la notificación
    private fun  mostrarNoti2(){
        //validar la versión del dispositivo
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            //pedir permiso al usuario nuevamente
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                CODIGO_PERMISO
            )
            Toast.makeText(this, "autoriza el permiso y vuelve a intentar", Toast.LENGTH_SHORT).show()

            return
        }
        //configurar la notificación
        val  notificacion = NotificationCompat.Builder(this, CANAL_ID)
            .setSmallIcon(R.drawable.correo)
            .setContentTitle("APP PELIS")
            .setContentText("Una peli fue eliminada en la base de datos")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        //mandar la notificación
        NotificationManagerCompat
            .from(this)
            .notify(NOTIFICACION_ID,notificacion)

    }

}
