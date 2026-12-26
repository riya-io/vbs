package com.vbs.demo.controllers;
import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.respositories.HistoryRepo;
import com.vbs.demo.respositories.TransactionRepo;
import com.vbs.demo.respositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;

    @Autowired
    TransactionRepo transactionRepo;

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        userRepo.save(user);
        return"Successfully Registered";
    }
@PostMapping("/login")
    public String login(@RequestBody LoginDto U){

        User user = userRepo.findByUsername(U.getUsername());
        if(user==null){
            return "user not found";
        }
        if (!U.getPassword().equals(user.getPassword())){
            return "wrong password";
        }
        if (!U.getRole().equals(user.getRole())){
            return "Role incorrect";
        }
       return String.valueOf(user.getId());

}
    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());

        return displayDto;
    }
    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj) {
        User user = userRepo.findById(obj.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (obj.getKey().equalsIgnoreCase("name")) {
            if (user.getName().equalsIgnoreCase(obj.getValue())) {
                return "Name can't be same";
            }
            user.setName(obj.getValue());
        } else if (obj.getKey().equalsIgnoreCase("password")) {
            if (user.getPassword().equalsIgnoreCase(obj.getValue())) {
                return "Password can't be same";
            }
            user.setPassword(obj.getValue());
        } else if (obj.getKey().equalsIgnoreCase("email")) {
            if (user.getEmail().equalsIgnoreCase(obj.getValue())) {
                return "Email can't be same";
            }
            User user2 = userRepo.findByEmail(obj.getValue());
            if (user2 != null) {
                return "Email already exists";
            }
            user.setEmail(obj.getValue());
        } else {
            return "Invalid key";
        }

        userRepo.save(user);
        return "Update successfully";
    }

    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy, @RequestParam String order) {
        Sort sort;
        if (order.equalsIgnoreCase("desc")) {
            sort = Sort.by(sortBy).descending();
        } else {
            sort = Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("Customer", sort);
    }

    @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User user, @PathVariable int adminId) {
        History h1 = new History();
        h1.setDescription(" Admin " + adminId + " Created User " + user.getUsername());

        historyRepo.save(h1);
        userRepo.save(user);

        if (user.getBalance() > 0) {
            Transactions t = new Transactions();
            t.setAmount(user.getBalance());
            t.setCurrBalance(user.getBalance());
            t.setDescription("Rs " + user.getBalance() + " Deposited successfully");
            t.setUserId(user.getId());
            transactionRepo.save(t);
        }

        return "User added successfully";
    }
    @GetMapping("/users/{keyword}")
    public List<User> search(@PathVariable String keyword) {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword, "Customer");
    }
    @DeleteMapping("/delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId, @PathVariable int adminId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getBalance() > 0) {
            return "Balance should be zero";
        }

        History h1 = new History();
        h1.setDescription("Admin " + adminId + " deleted user " + user.getUsername());

        historyRepo.save(h1);
        userRepo.delete(user);

        return "User deleted successfully";
    }
    @GetMapping("/histories")
    public List<History> giveHistory() {
        return historyRepo.findAll();
    }
}
