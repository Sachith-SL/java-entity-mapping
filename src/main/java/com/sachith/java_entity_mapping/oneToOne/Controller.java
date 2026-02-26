package com.sachith.java_entity_mapping.oneToOne;

import com.sachith.java_entity_mapping.dto.BaseResponse;
import com.sachith.java_entity_mapping.dto.EmployeeDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class Controller {

    private final EmployeeRepository empRepository;

    public Controller(EmployeeRepository empRepository) {
        this.empRepository = empRepository;
    }

    @GetMapping("/employee")
    public List<Employee> getEmployees() {
        return empRepository.findAll();
    }

    @GetMapping("/employee/{id}")
    public ResponseEntity<EmployeeDTO> getEmployeeById(@PathVariable @NonNull Integer id) {
        return empRepository.findById(id)
                .map(emp -> {
                    EmployeeDTO dto = new EmployeeDTO();
                    dto.setName(emp.getName());
                    if (emp.getAddress() != null) {
                        dto.setAddress(emp.getAddress().getName());
                    }
                    return ResponseEntity.ok(dto);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/employee")
    public ResponseEntity<BaseResponse> saveEmployee(@RequestBody @NonNull EmployeeDTO request) {

        Employee empData = new Employee();
        Address address  = new Address();
        empData.setName(request.getName());
        address.setName(request.getAddress());
        empData.setAddress(address);

        empRepository.save(empData);
        return ResponseEntity.ok(new BaseResponse("Data saved"));
    }

    @PutMapping("/employee/{id}")
    public ResponseEntity<BaseResponse> updateEmployee(@PathVariable @NonNull Integer id,
            @RequestBody @NonNull EmployeeDTO empData) {
        return empRepository.findById(id)
                .map(existingEmp -> {
                    existingEmp.setName(empData.getName());
                    Address address = existingEmp.getAddress();
                    if (address == null) {
                        address = new Address();
                    }
                    address.setName(empData.getAddress());
                    existingEmp.setAddress(address);
                    empRepository.save(existingEmp);
                    return ResponseEntity.ok(new BaseResponse("Data Updated"));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/employee/{id}")
    public ResponseEntity<BaseResponse> deleteEmployee(@PathVariable @NonNull Integer id) {
        return empRepository.findById(id)
                .map((@NonNull Employee existingEmp) -> {
                    empRepository.delete(existingEmp);
                    return ResponseEntity.ok(new BaseResponse("Data Deleted"));
                })
                .orElse(ResponseEntity.notFound().build());
    }

}
