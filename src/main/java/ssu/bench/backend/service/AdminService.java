package ssu.bench.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssu.bench.backend.exceptions.UserNotFoundException;
import ssu.bench.backend.models.User;
import ssu.bench.backend.repository.UsersRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {
    private final UsersRepository usersRepository;

    @Transactional
    public void setUserBlocked(int userId, boolean blocked) {
        User user = usersRepository.findById(userId).orElseThrow(() -> {
            log.atInfo()
                    .setMessage("User not found")
                    .addKeyValue("user_id", userId)
                    .log();
            return new UserNotFoundException(userId);
        });
        user.setBlocked(blocked);
        usersRepository.save(user);
    }
}
