package cn.study_room.service;

import cn.study_room.entity.Room;
import cn.study_room.repository.RoomRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class SignCodeScheduler {

    private final RoomRepository roomRepository;
    private final SignCodeService signCodeService;
    private final SystemConfigService configService;

    private LocalDateTime lastRefresh = LocalDateTime.now();

    public SignCodeScheduler(RoomRepository roomRepository,
                             SignCodeService signCodeService,
                             SystemConfigService configService) {
        this.roomRepository = roomRepository;
        this.signCodeService = signCodeService;
        this.configService = configService;
    }

    @Scheduled(fixedRate = 60_000)
    public void refreshIfNeeded() {
        int intervalMinutes = configService.get("signCodeIntervalMinutes", 180);
        LocalDateTime now = LocalDateTime.now();
        if (lastRefresh.plusMinutes(intervalMinutes).isAfter(now)) {
            return;
        }

        List<Room> activeRooms = roomRepository.findByIsActiveTrue();
        for (Room room : activeRooms) {
            signCodeService.generateCode(room);
        }
        lastRefresh = now;
        System.out.println("签到码已自动刷新（间隔 " + intervalMinutes + " 分钟）");
    }
}
