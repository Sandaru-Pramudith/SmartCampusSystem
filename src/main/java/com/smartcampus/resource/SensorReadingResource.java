package com.smartcampus.resource;

import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import com.smartcampus.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)

public class SensorReadingResource {

    private final String sensorId;
    private final DataStore store = DataStore.getInstance();

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    
    // get reading history
    @GET
    public Response getReadings() {
        Sensor sensor = store.getSensors().get(sensorId);
        
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", "sensor not found: " + sensorId))
                .build();
        }
        List<SensorReading> history = 
            store.getReadings().getOrDefault(sensorId, List.of());
        return Response.ok(history).build();
    }

    
    // add new reading
    @POST
    public Response addReading(SensorReading reading) {
        Sensor sensor = store.getSensors().get(sensorId);
        
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", "sensor not found: " + sensorId))
                .build();
        }
        
        // block MAINTENANCE sensors
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                "sensor '" + sensorId + "' is under MAINTENANCE " + "and cannot accept new readings.");
        }
        
        // create reading with auto UUID and timestamp
        SensorReading newReading = new SensorReading(reading.getValue());

        store.getReadings()
             .computeIfAbsent(sensorId, k -> new java.util.ArrayList<>())
             .add(newReading);

        // update parent sensor currentValue
        sensor.setCurrentValue(newReading.getValue());
        return Response.status(Response.Status.CREATED)
            .entity(newReading).build();
    }
}