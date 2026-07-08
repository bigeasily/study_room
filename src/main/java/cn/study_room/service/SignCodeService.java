package cn.study_room.service;

import cn.study_room.entity.Room;
import cn.study_room.entity.SignCode;
import cn.study_room.repository.SignCodeRepository;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class SignCodeService {

    private final SignCodeRepository signCodeRepository;

    public SignCodeService(SignCodeRepository signCodeRepository) {
        this.signCodeRepository = signCodeRepository;
    }

    public SignCode generateCode(Room room) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }

        SignCode signCode = new SignCode();
        signCode.setCode(sb.toString());
        signCode.setRoom(room);
        return signCodeRepository.save(signCode);
    }

    public String getLatestCodeForRoom(Long roomId) {
        return signCodeRepository.findTopByRoomIdOrderByCreatedAtDesc(roomId)
                .map(SignCode::getCode)
                .orElse(null);
    }
}
