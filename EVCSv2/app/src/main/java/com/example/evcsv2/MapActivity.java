package com.example.evcsv2;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MapActivity extends AppCompatActivity {

    private static final int REQUEST_PERMISSIONS_REQUEST_CODE = 1;

    private MapView map;
    private MyLocationNewOverlay locationOverlay;
    private Marker userMarker;
    private Button btnMyLocation;
    private Button btnBack;
    private Button btnSelectLocation;
    private Button btnFindNearestStation;
    private RequestQueue requestQueue;

    private boolean selectLocationMode = false;
    private boolean locationSelected = false;

    private GeoPoint selectedLocation;
    private Polyline pathLine;

    private List<Marker> evStationMarkers = new ArrayList<>();

    // Refined boundaries for Virudhunagar
    private static final double MIN_LAT = 9.518;
    private static final double MAX_LAT = 9.618;
    private static final double MIN_LON = 77.912;
    private static final double MAX_LON = 78.012;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ Enable Back Arrow in Toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("EV Map");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        Configuration.getInstance().load(
                getApplicationContext(),
                getSharedPreferences("osmdroid", MODE_PRIVATE)
        );
        Configuration.getInstance().setOsmdroidBasePath(getCacheDir());
        File tileCache = new File(getCacheDir(), "osmdroid");
        if (!tileCache.exists()) {
            tileCache.mkdirs();
        }

        setContentView(R.layout.activity_map);

        map = findViewById(R.id.map);
        btnMyLocation = findViewById(R.id.btnMyLocation);
        btnSelectLocation = findViewById(R.id.btnSelectLocation);
        btnFindNearestStation = findViewById(R.id.btnFindNearestStation);

        requestQueue = Volley.newRequestQueue(this);

        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.getController().setZoom(14.0);
        GeoPoint virudhunagarCenter = new GeoPoint(9.568, 77.962);
        map.getController().setCenter(virudhunagarCenter);

        locationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), map);
        locationOverlay.enableMyLocation();
        map.getOverlays().add(locationOverlay);

        userMarker = new Marker(map);
        userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        map.getOverlays().add(userMarker);

        MapEventsOverlay mapEventsOverlay = new MapEventsOverlay(new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                if (selectLocationMode && !locationSelected) {
                    if (isWithinVirudhunagar(p)) {
                        setUserLocationMarker(p);
                        selectedLocation = p;
                        locationSelected = true;
                        selectLocationMode = false;
                        btnSelectLocation.setVisibility(Button.GONE);
                        Toast.makeText(MapActivity.this, "Your location is set!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MapActivity.this, "Please select a location within Virudhunagar", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (locationSelected) {
                    Toast.makeText(MapActivity.this, "Location already selected. Reset to choose another.", Toast.LENGTH_SHORT).show();
                }
                return false;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                return false;
            }
        });
        map.getOverlays().add(0, mapEventsOverlay);

        btnMyLocation.setOnClickListener(v -> {
            if (!locationSelected) {
                btnSelectLocation.setVisibility(Button.VISIBLE);
                GeoPoint myLocation = locationOverlay.getMyLocation();
                if (myLocation != null && isWithinVirudhunagar(myLocation)) {
                    map.getController().setCenter(myLocation);
                    updateMarkerWithAddress(myLocation);
                } else {
                    Toast.makeText(this, "Current location is outside Virudhunagar or unavailable", Toast.LENGTH_SHORT).show();
                    map.getController().setCenter(virudhunagarCenter);
                }
            }
        });


        btnSelectLocation.setOnClickListener(v -> {
            if (!locationSelected) {
                selectLocationMode = true;
                Toast.makeText(this, "Tap anywhere on the map to select your location within Virudhunagar", Toast.LENGTH_SHORT).show();
            } else {
                locationSelected = false;
                selectLocationMode = true;
                userMarker.setPosition(null);
                if (pathLine != null) {
                    map.getOverlays().remove(pathLine);
                    pathLine = null;
                }
                map.invalidate();
                Toast.makeText(this, "Location reset. Tap to select a new location within Virudhunagar.", Toast.LENGTH_SHORT).show();
            }
        });

        btnFindNearestStation.setOnClickListener(v -> findAndShowRoadRouteToNearestStation());

        requestPermissionsIfNecessary(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });

        locationOverlay.runOnFirstFix(() -> runOnUiThread(() -> {
            GeoPoint myLocation = locationOverlay.getMyLocation();
            if (myLocation != null && isWithinVirudhunagar(myLocation)) {
                updateMarkerWithAddress(myLocation);
            } else {
                map.getController().setCenter(virudhunagarCenter);
                Toast.makeText(this, "Location outside Virudhunagar, defaulting to Virudhunagar center", Toast.LENGTH_SHORT).show();
            }
        }));

        // ✅ Add fixed EV stations
        addFixedEVChargingStations();
    }

    // ✅ Back arrow click handling
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private boolean isWithinVirudhunagar(GeoPoint point) {
        double lat = point.getLatitude();
        double lon = point.getLongitude();
        return lat >= MIN_LAT && lat <= MAX_LAT && lon >= MIN_LON && lon <= MAX_LON;
    }

    private void addFixedEVChargingStations() {
        double[][] stations = {
                {9.561, 77.955}, {9.570, 77.960}, {9.447, 77.583}, {9.580, 77.980},
                {9.600, 77.960}, {9.568, 77.962}, {9.587, 77.970}, {9.555, 77.945},
                {9.540, 77.930}, {9.580, 77.940}, {9.568, 77.965}, {9.572, 77.952},
                {9.590, 77.975}, {9.550, 77.940}, {9.585, 77.930}, {9.530, 77.980},
                {9.595, 77.985}, {9.560, 77.985}, {9.540, 77.970}, {9.600, 77.965}
        };

        for (int i = 0; i < stations.length; i++) {
            GeoPoint stationPoint = new GeoPoint(stations[i][0], stations[i][1]);
            Marker stationMarker = new Marker(map);
            stationMarker.setPosition(stationPoint);
            stationMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            stationMarker.setIcon(getResources().getDrawable(R.drawable.ev_station, null));
            stationMarker.setTitle("EV Charging Station #" + (i + 1));
            map.getOverlays().add(stationMarker);
            evStationMarkers.add(stationMarker);
        }
    }

    private void setUserLocationMarker(GeoPoint point) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(point.getLatitude(), point.getLongitude(), 1);
            String placeName = (addresses != null && !addresses.isEmpty())
                    ? addresses.get(0).getAddressLine(0)
                    : "Unknown Location in Virudhunagar";

            userMarker.setPosition(point);
            userMarker.setTitle("Your Location:\n" + placeName);
            userMarker.showInfoWindow();
            map.getController().setCenter(point);

        } catch (IOException e) {
            e.printStackTrace();
            userMarker.setPosition(point);
            userMarker.setTitle("Unknown Location in Virudhunagar");
            userMarker.showInfoWindow();
            map.getController().setCenter(point);
        }
    }

    private void findAndShowRoadRouteToNearestStation() {
        if (selectedLocation == null || evStationMarkers.isEmpty()) {
            Toast.makeText(this, "Please select your location first", Toast.LENGTH_SHORT).show();
            return;
        }

        Marker nearestStation = null;
        double minDistance = Double.MAX_VALUE;
        for (Marker station : evStationMarkers) {
            double distance = selectedLocation.distanceToAsDouble(station.getPosition());
            if (distance < minDistance) {
                minDistance = distance;
                nearestStation = station;
            }
        }

        if (nearestStation == null) {
            Toast.makeText(this, "No EV stations found", Toast.LENGTH_SHORT).show();
            return;
        }

        final Marker finalNearestStation = nearestStation;

        String url = "https://router.project-osrm.org/route/v1/driving/"
                + selectedLocation.getLongitude() + "," + selectedLocation.getLatitude() + ";"
                + finalNearestStation.getPosition().getLongitude() + "," + finalNearestStation.getPosition().getLatitude()
                + "?overview=full&geometries=geojson";

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        JSONArray routes = response.getJSONArray("routes");
                        if (routes.length() == 0) {
                            Toast.makeText(MapActivity.this, "No route found", Toast.LENGTH_LONG).show();
                            return;
                        }

                        JSONArray coords = routes.getJSONObject(0)
                                .getJSONObject("geometry")
                                .getJSONArray("coordinates");

                        List<GeoPoint> geoPoints = new ArrayList<>();
                        for (int i = 0; i < coords.length(); i++) {
                            JSONArray point = coords.getJSONArray(i);
                            double lon = point.getDouble(0);
                            double lat = point.getDouble(1);
                            geoPoints.add(new GeoPoint(lat, lon));
                        }

                        if (pathLine != null) {
                            map.getOverlays().remove(pathLine);
                        }

                        pathLine = new Polyline();
                        pathLine.setPoints(geoPoints);
                        pathLine.setColor(Color.BLUE);
                        pathLine.setWidth(8f);
                        pathLine.setTitle("Route to EV Station");
                        map.getOverlays().add(pathLine);

                        map.getController().setCenter(finalNearestStation.getPosition());
                        map.invalidate();

                        Toast.makeText(MapActivity.this, "Route displayed successfully", Toast.LENGTH_SHORT).show();

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(MapActivity.this, "Error parsing route: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    Toast.makeText(MapActivity.this, "Failed to fetch route", Toast.LENGTH_LONG).show();
                    error.printStackTrace();
                }
        );

        requestQueue.add(jsonObjectRequest);
    }

    @Override
    protected void onResume() {
        super.onResume();
        map.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        map.onPause();
    }

    private void requestPermissionsIfNecessary(String[] permissions) {
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSIONS_REQUEST_CODE);
                return;
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                locationOverlay.enableMyLocation();
            } else {
                Toast.makeText(this, "Location permissions denied. Some features may not work.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void updateMarkerWithAddress(GeoPoint point) {
        double lat = point.getLatitude();
        double lon = point.getLongitude();

        if (lat >= MIN_LAT && lat <= MAX_LAT && lon >= MIN_LON && lon <= MAX_LON) {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            try {
                List<Address> addresses = geocoder.getFromLocation(lat, lon, 1);
                String placeName = (addresses != null && !addresses.isEmpty())
                        ? addresses.get(0).getAddressLine(0)
                        : "Unknown Location in Virudhunagar";

                userMarker.setPosition(point);
                userMarker.setTitle("Your Location:\n" + placeName);
                userMarker.showInfoWindow();
                map.getController().setCenter(point);

            } catch (IOException e) {
                e.printStackTrace();
                userMarker.setPosition(point);
                userMarker.setTitle("Unknown Location in Virudhunagar");
                userMarker.showInfoWindow();
                map.getController().setCenter(point);
            }
        } else {
            Toast.makeText(this, "Location is outside Virudhunagar", Toast.LENGTH_SHORT).show();
            map.getController().setCenter(new GeoPoint(9.568, 77.962));
        }
    }
}
