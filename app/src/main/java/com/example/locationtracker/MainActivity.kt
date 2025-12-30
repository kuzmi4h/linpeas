package com.example.locationtracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.yandex.mapkit.Animation
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.layers.ObjectEvent
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.IconStyle
import com.yandex.mapkit.map.RotationType
import com.yandex.mapkit.mapview.MapView
import com.yandex.mapkit.user_location.UserLocationLayer
import com.yandex.mapkit.user_location.UserLocationObjectListener
import com.yandex.mapkit.user_location.UserLocationView
import com.yandex.runtime.image.ImageProvider

class MainActivity : AppCompatActivity(), UserLocationObjectListener {
    private lateinit var mapView: MapView
    private lateinit var userLocationLayer: UserLocationLayer

    companion object {
        private const val PERMISSIONS_REQUEST_CODE = 100
        private val PERMISSIONS = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализация MapKit
        MapKitFactory.setApiKey(getString(R.string.yandex_mapkit_api_key))
        MapKitFactory.initialize(this)

        mapView = findViewById(R.id.mapview)

        // Устанавливаем начальную позицию камеры (Москва)
        mapView.map.setCameraPosition(
            CameraPosition(Point(55.7558, 37.6173), 15f, 0f, 0f),
            0.5f,
            Animation(Animation.Type.SMOOTH, 1f)
        )

        // Проверяем разрешения на доступ к местоположению
        if (hasPermissions()) {
            startLocationTracking()
        } else {
            requestPermissions()
        }
    }

    private fun hasPermissions(): Boolean {
        return PERMISSIONS.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(this, PERMISSIONS, PERMISSIONS_REQUEST_CODE)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSIONS_REQUEST_CODE) {
            if (hasPermissions()) {
                startLocationTracking()
            } else {
                // Пользователь отклонил разрешения
                // В реальном приложении нужно показать сообщение и предложить альтернативные способы
            }
        }
    }

    private fun startLocationTracking() {
        userLocationLayer = mapView.map.location.addUserLocationLayer("user_layer")
        userLocationLayer.setVisible(true)
        userLocationLayer.setHeadingEnabled(true)
        userLocationLayer.setObjectListener(this)
    }

    override fun onStop() {
        super.onStop()
        mapView.onStop()
        MapKitFactory.getInstance().onStop()
    }

    override fun onStart() {
        super.onStart()
        mapView.onStart()
        MapKitFactory.getInstance().onStart()
    }

    // Реализация интерфейса UserLocationObjectListener
    override fun onObjectAdded(userLocationView: UserLocationView) {
        // Центрируем карту на текущем местоположении
        mapView.map.move(
            CameraPosition(userLocationView.anchor.getPosition(), 15f, 0f, 0f),
            Animation(Animation.Type.SMOOTH, 1f),
            null
        )
    }

    override fun onObjectRemoved(p0: UserLocationView) {}

    override fun onObjectUpdated(p0: UserLocationView, p1: ObjectEvent) {}
}