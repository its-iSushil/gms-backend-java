package com.example.gym_management_system.Gym.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.gym_management_system.Gym.dto.GymResponse;
import com.example.gym_management_system.Gym.entity.Gym;
import com.example.gym_management_system.Gym.repository.GymUserRepository;
import com.example.gym_management_system.User.Entity.User;

import jakarta.transaction.Transactional;

@Service
public class GymService {

    private final GymUserRepository gymUserRepository;

    public GymService(GymUserRepository gymUserRepository) {
        this.gymUserRepository = gymUserRepository;
    }

    /**
     * Gym creation is vendor-only via POST /api/v1/vendor/gyms.
     */
    @Transactional
    public List<GymResponse> getMyGyms(User currentUser) {
        return gymUserRepository.findByUser_UserIdAndStatus(currentUser.getUserId(), "ACTIVE")
                .stream()
                .map(gu -> toResponse(gu.getGym(), gu.getRole().name()))
                .toList();
    }

    private GymResponse toResponse(Gym gym, String role) {
        GymResponse response = new GymResponse();
        response.setGymId(gym.getGymId());
        response.setGymName(gym.getGymName());
        response.setOwnerUserId(gym.getOwner().getUserId());
        response.setEmail(gym.getEmail());
        response.setPhoneNumber(gym.getPhoneNumber());
        response.setAddress(gym.getAddress());
        response.setCity(gym.getCity());
        response.setState(gym.getState());
        response.setCountry(gym.getCountry());
        response.setPincode(gym.getPincode());
        response.setStatus(gym.getStatus());
        response.setRole(role);
        return response;
    }
}
