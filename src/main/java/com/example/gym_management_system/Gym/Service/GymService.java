package com.example.gym_management_system.Gym.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.Gym.dto.CreateGymRequest;
import com.example.gym_management_system.Gym.dto.GymResponse;
import com.example.gym_management_system.Gym.entity.Gym;
import com.example.gym_management_system.Gym.entity.GymUser;
import com.example.gym_management_system.Gym.repository.GymRepository;
import com.example.gym_management_system.Gym.repository.GymUserRepository;
import com.example.gym_management_system.User.Entity.User;

import jakarta.transaction.Transactional;

@Service
public class GymService {

    private final GymRepository gymRepository;
    private final GymUserRepository gymUserRepository;

    public GymService(GymRepository gymRepository, GymUserRepository gymUserRepository) {
        this.gymRepository = gymRepository;
        this.gymUserRepository = gymUserRepository;
    }

    @Transactional
    public GymResponse createGym(CreateGymRequest createGymRequest, User currentUser) {
        if (!gymRepository.findByOwner_UserId(currentUser.getUserId()).isEmpty()) {
            throw new IllegalArgumentException("You already own a gym");
        }

        Gym gym = new Gym();
        gym.setGymName(createGymRequest.getGymName());
        gym.setOwner(currentUser);
        gym.setEmail(createGymRequest.getEmail());
        gym.setPhoneNumber(createGymRequest.getPhoneNumber());
        gym.setAddress(createGymRequest.getAddress());
        gym.setCity(createGymRequest.getCity());
        gym.setState(createGymRequest.getState());
        gym.setCountry(createGymRequest.getCountry());
        gym.setPincode(createGymRequest.getPincode());
        gym.setStatus("ACTIVE");
        

        Gym savedGym = gymRepository.save(gym);

        GymUser gymUser = new GymUser();
        gymUser.setGym(savedGym);
        gymUser.setUser(currentUser);
        gymUser.setRole(GymRoles.OWNER);
        gymUser.setStatus("ACTIVE");
        gymUserRepository.save(gymUser);

        return toResponse(savedGym, GymRoles.OWNER.name());
        
    }

    @Transactional()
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
