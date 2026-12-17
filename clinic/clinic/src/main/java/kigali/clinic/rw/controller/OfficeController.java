package kigali.clinic.rw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.service.OfficeService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController 
@RequestMapping (value = "/api/office")
public class OfficeController {
    

    @Autowired 
    private OfficeService officeServ;

    @PostMapping(value="/save")
    public ResponseEntity<?> saveOffice(@RequestBody Office office){
         
       String returnedMessage =  officeServ.saveOffice(office);

       if(returnedMessage.equals("Office saved successfully")){
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
       }else{
        return new ResponseEntity<>("Office is already exist", HttpStatus.CONFLICT);
       }

       
    } 
}
