package cn.study_room.service;

import cn.study_room.dto.response.RoomResponse;
import cn.study_room.entity.Room;
import cn.study_room.repository.BookingRepository;
import cn.study_room.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;

    public RoomService(RoomRepository roomRepository, BookingRepository bookingRepository) {
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<RoomResponse> getActiveRooms() {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();

        return roomRepository.findByIsActiveTrue().stream()
                .map(room -> {
                    int occupied = bookingRepository.findOccupiedSeats(room.getId(), todayStart).size();
                    int available = room.getSeatCount() - occupied;
                    return RoomResponse.from(room, Math.max(available, 0));
                })
                .collect(Collectors.toList());
    }

    public RoomResponse getRoomDetail(Long id) {
        Room room = getRoomById(id);
        LocalDate today = LocalDate.now();
        int occupied = bookingRepository.findOccupiedSeats(id, today.atStartOfDay()).size();
        return RoomResponse.from(room, Math.max(room.getSeatCount() - occupied, 0));
    }

    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("自习室不存在"));
    }

    public Room createRoom(String name, Integer seatCount, String photo) {
        Room room = new Room();
        room.setName(name);
        room.setSeatCount(seatCount);
        room.setPhoto(photo != null ? photo : "");
        return roomRepository.save(room);
    }

    public Room updateRoom(Long id, String name, Integer seatCount, String photo, Boolean isActive) {
        Room room = getRoomById(id);
        if (name != null) room.setName(name);
        if (seatCount != null) room.setSeatCount(seatCount);
        if (photo != null) room.setPhoto(photo);
        if (isActive != null) room.setIsActive(isActive);
        return roomRepository.save(room);
    }

    public void deleteRoom(Long id) {
        Room room = getRoomById(id);
        room.setIsActive(false);
        roomRepository.save(room);
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }
}
