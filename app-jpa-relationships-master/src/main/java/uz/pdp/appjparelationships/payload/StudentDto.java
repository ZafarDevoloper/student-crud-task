package uz.pdp.appjparelationships.payload;

import lombok.Data;

import java.util.List;

@Data
public class StudentDto {
    private String firstName;
    private String lastName;

    // Address ma'lumotlari
    private String city;
    private String district;
    private String street;

    // Group ID
    private Integer groupId;

    // Subject ID lar ro'yxati
    private List<Integer> subjectIds;
}