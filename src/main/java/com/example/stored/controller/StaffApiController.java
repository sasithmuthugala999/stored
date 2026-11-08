package com.example.stored.controller;

import com.example.stored.model.StaffMember;
import com.example.stored.service.StoreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/staff")
@CrossOrigin


public class StaffApiController {
    private final StoreService storeService;
    public StaffApiController(StoreService storeService)
    { this.storeService = storeService; }


    @GetMapping public List<StaffMember> all()
    { return storeService.getStaff(); }


    @GetMapping("/{id}") public StaffMember one(@PathVariable Long id)
    { return storeService.getStaffMember(id); }


    @PostMapping @ResponseStatus(HttpStatus.CREATED) public StaffMember create(@Valid @RequestBody StaffMember staff)
    { return storeService.createStaff(staff); }


    @PutMapping("/{id}") public StaffMember update(@PathVariable Long id, @Valid @RequestBody StaffMember staff)
    { return storeService.updateStaff(id, staff); }


    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { storeService.deleteStaff(id); }
}
