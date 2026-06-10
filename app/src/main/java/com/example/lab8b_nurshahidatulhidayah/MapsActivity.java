package com.example.lab8b_nurshahidatulhidayah;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Toast;
import android.widget.Button;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;

import org.json.JSONArray;
import org.json.JSONObject;


import com.example.lab8b_nurshahidatulhidayah.databinding.ActivityMapsBinding;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.Task;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;

    private FusedLocationProviderClient client;
    private LatLng currentLatLng;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 44;

    private static final String API_KEY = "AIzaSyDr64tr-Y3YopYDi7PmbUou96Q0o3wSYlI";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        com.example.lab8b_nurshahidatulhidayah.databinding.ActivityMapsBinding binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        client = LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }

        Button btnMosque = findViewById(R.id.btnMosque);
        Button btnSchool = findViewById(R.id.btnSchool);
        Button btnHospital = findViewById(R.id.btnHospital);

        btnMosque.setOnClickListener(v -> searchNearby("mosque"));
        btnSchool.setOnClickListener(v -> searchNearby("school"));
        btnHospital.setOnClickListener(v -> searchNearby("hospital"));



        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        mMap = googleMap;

        mMap.setOnMarkerClickListener(marker -> {

            String placeId = (String) marker.getTag();

            if (placeId != null) {

                Intent intent =
                        new Intent(MapsActivity.this, PlaceDetailActivity.class);

                intent.putExtra("place_id", placeId);
                startActivity(intent);

                return true;
            }

            return false;
        });

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {

            mMap.setMyLocationEnabled(true);
            getCurrentLocation();
        }
    }

    private void getCurrentLocation() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                &&
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {

            return;
        }

        Task<Location> task = client.getLastLocation();

        task.addOnSuccessListener(location -> {

            if (location != null) {

                currentLatLng = new LatLng(
                        location.getLatitude(),
                        location.getLongitude());

                mMap.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(
                                currentLatLng,
                                15));

                mMap.addMarker(
                        new MarkerOptions()
                                .position(currentLatLng)
                                .title("You are here"));

            } else {

                Toast.makeText(
                        MapsActivity.this,
                        "Unable to fetch location",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE
                && grantResults.length > 0
                && grantResults[0]
                == PackageManager.PERMISSION_GRANTED) {

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED
                    &&
                    ActivityCompat.checkSelfPermission(
                            this,
                            Manifest.permission.ACCESS_COARSE_LOCATION)
                            != PackageManager.PERMISSION_GRANTED) {

                return;
            }

            mMap.setMyLocationEnabled(true);
            getCurrentLocation();

        } else {

            Toast.makeText(
                    this,
                    "Location permission required",
                    Toast.LENGTH_SHORT).show();
        }
    }
    private void searchNearby(String type) {

        if (currentLatLng == null) {
            Toast.makeText(this, "Location not ready yet", Toast.LENGTH_SHORT).show();
            return;
        }

        String url =
                "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
                        "location=" + currentLatLng.latitude + "," + currentLatLng.longitude +
                        "&radius=5000" +
                        "&type=" + type +
                        "&key=" + API_KEY;

        mMap.clear();

        mMap.addMarker(new MarkerOptions()
                .position(currentLatLng)
                .title("You are here"));

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {

                    try {

                        Toast.makeText(
                                MapsActivity.this,
                                "Status = " + response.optString("status"),
                                Toast.LENGTH_SHORT
                        ).show();

                        JSONArray results = response.getJSONArray("results");

                        Toast.makeText(
                                MapsActivity.this,
                                "Jumlah result = " + results.length(),
                                Toast.LENGTH_SHORT
                        ).show();

                        for (int i = 0; i < results.length(); i++) {

                            JSONObject place = results.getJSONObject(i);

                            JSONObject location =
                                    place.getJSONObject("geometry")
                                            .getJSONObject("location");

                            String name = place.getString("name");
                            String placeId = place.getString("place_id");

                            LatLng latLng = new LatLng(
                                    location.getDouble("lat"),
                                    location.getDouble("lng")
                            );

                            com.google.android.gms.maps.model.Marker marker =
                                    mMap.addMarker(
                                            new MarkerOptions()
                                                    .position(latLng)
                                                    .title(name)
                                                    .icon(BitmapDescriptorFactory.defaultMarker(
                                                            BitmapDescriptorFactory.HUE_AZURE))
                                    );

                            if (marker != null) {
                                marker.setTag(placeId);
                            }
                        }

                    } catch (Exception e) {
                        Toast.makeText(
                                MapsActivity.this,
                                e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }

                },
                error -> Toast.makeText(
                        MapsActivity.this,
                        error.toString(),
                        Toast.LENGTH_LONG
                ).show()
        );

        queue.add(request);

    }
}