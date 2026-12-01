package vn.rikkei.cinemabox.showtime;

public record RoomResponse(Long id, String name, Integer totalSeats) {

    public static RoomResponse from(Room room) {
        return new RoomResponse(room.getId(), room.getName(), room.getTotalSeats());
    }
}
