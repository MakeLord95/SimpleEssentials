package fi.makelord95.simpleEssentials.models;


import java.util.UUID;

public record Home(String homeName, UUID world, double x, double y, double z, double yaw, double pitch) {
}
