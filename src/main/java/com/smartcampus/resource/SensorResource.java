package com.smartcampus.resource;

import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)

public class SensorResource {

    private final DataStore store = DataStore.getInstance();

    // list all sensors with optional type
    @GET
    public Response getSensors(@QueryParam("type") String type) {
        List<Sensor> list = new ArrayList<>(store.getSensors().values());
        
        if (type != null && !type.isBlank()) {
            list = list.stream()
                .filter(s -> s.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
        }
        return Response.ok(list).build();
    }

    
    //  get single sensor
    @GET
    @Path("/{sensorId}")
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = store.getSensors().get(sensorId);
        
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", "sensor not found: " + sensorId))
                .build();
        }
        return Response.ok(sensor).build();
    }

    
    // create a new sensor
    @POST
    public Response createSensor(Sensor sensor) {
        
        if (sensor == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("error", "request body is missing"))
                .build();
        }
        
        if (sensor.getId() == null || sensor.getId().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("error", "sensor id is required"))
                .build();
        }
        
        if (store.getSensors().containsKey(sensor.getId())) {
            return Response.status(Response.Status.CONFLICT)
                .entity(Map.of("error", "sensor with this id already exists"))
                .build();
        }
        
        // check whether have valid roomid
        if (sensor.getRoomId() == null || 
            !store.getRooms().containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException(
                "The roomId '" + sensor.getRoomId() + "' not exist " +
                " create the room before registering a sensor ");
        }
        
        // link sensors to the room
        store.getRooms().get(sensor.getRoomId())
             .getSensorIds().add(sensor.getId());
        store.getSensors().put(sensor.getId(), sensor);
        store.getReadings().put(sensor.getId(), new ArrayList<>());

        return Response.status(Response.Status.CREATED)
                .header("location", "/api/v1/sensors/" + sensor.getId())
                .entity(sensor)
                .build();
    }

    
    // update sensor status
    @PUT
    @Path("/{sensorId}")
    public Response updateSensor(@PathParam("sensorId") String sensorId, Sensor updated) {
        Sensor existing = store.getSensors().get(sensorId);
        
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", "sensor not found: " + sensorId))
                .build();
        }
        
        if (updated.getStatus() != null) {
            String s = updated.getStatus().toUpperCase();
            if (!s.equals("ACTIVE") && !s.equals("MAINTENANCE") && 
                !s.equals("OFFLINE")) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Status must be ACTIVE, MAINTENANCE, or OFFLINE"))
                    .build();
            }
            existing.setStatus(s);
        }
        
        if (updated.getType() != null) existing.setType(updated.getType());
        if (updated.getCurrentValue() != 0.0) 
            existing.setCurrentValue(updated.getCurrentValue());
        return Response.ok(existing).build();
    }

    
    // delete a sensor
    @DELETE
    @Path("/{sensorId}")
    public Response deleteSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = store.getSensors().get(sensorId);
        
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", "sensor not found: " + sensorId))
                .build();
        }
        
        // Unlink from room
        if (sensor.getRoomId() != null) {
            Room room = store.getRooms().get(sensor.getRoomId());
            if (room != null) {
                room.getSensorIds().remove(sensorId);
            }
        }
        
        store.getSensors().remove(sensorId);
        store.getReadings().remove(sensorId);
        return Response.noContent().build();
    }

    
    // resource locator for readings
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingsResource(
            @PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }
}