package uz.pdp.appjparelationships.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import uz.pdp.appjparelationships.entity.Address;
import uz.pdp.appjparelationships.entity.Group;
import uz.pdp.appjparelationships.entity.Student;
import uz.pdp.appjparelationships.entity.Subject;
import uz.pdp.appjparelationships.payload.StudentDto;
import uz.pdp.appjparelationships.repository.AddressRepository;
import uz.pdp.appjparelationships.repository.GroupRepository;
import uz.pdp.appjparelationships.repository.StudentRepository;
import uz.pdp.appjparelationships.repository.SubjectRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    StudentRepository studentRepository;

    @Autowired
    AddressRepository addressRepository;

    @Autowired
    GroupRepository groupRepository;

    @Autowired
    SubjectRepository subjectRepository;


    // ============================================================
    // 1. READ — Vazirlik uchun (barcha studentlar, pageable)
    // GET /student/forMinistry?page=0
    // ============================================================
    @GetMapping("/forMinistry")
    public Page<Student> getStudentListForMinistry(@RequestParam int page) {
        Pageable pageable = PageRequest.of(page, 10);
        return studentRepository.findAll(pageable);
    }


    // ============================================================
    // 2. READ — Universitet uchun (universitetga tegishli studentlar)
    // GET /student/forUniversity/{universityId}?page=0
    // ============================================================
    @GetMapping("/forUniversity/{universityId}")
    public Page<Student> getStudentListForUniversity(@PathVariable Integer universityId,
                                                     @RequestParam int page) {
        Pageable pageable = PageRequest.of(page, 10);
        return studentRepository.findAllByGroup_Faculty_UniversityId(universityId, pageable);
    }


    // ============================================================
    // 3. READ — Fakultet dekanat uchun (fakultetga tegishli studentlar)
    // GET /student/forFaculty/{facultyId}?page=0
    // ============================================================
    @GetMapping("/forFaculty/{facultyId}")
    public Page<Student> getStudentListForFaculty(@PathVariable Integer facultyId,
                                                  @RequestParam int page) {
        Pageable pageable = PageRequest.of(page, 10);
        return studentRepository.findAllByGroup_FacultyId(facultyId, pageable);
    }


    // ============================================================
    // 4. READ — Guruh rahbari uchun (guruhga tegishli studentlar)
    // GET /student/forGroup/{groupId}?page=0
    // ============================================================
    @GetMapping("/forGroup/{groupId}")
    public Page<Student> getStudentListForGroup(@PathVariable Integer groupId,
                                                @RequestParam int page) {
        Pageable pageable = PageRequest.of(page, 10);
        return studentRepository.findAllByGroupId(groupId, pageable);
    }


    // ============================================================
    // 5. READ — Bitta student (ID bo'yicha)
    // GET /student/{id}
    // ============================================================
    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable Integer id) {
        Optional<Student> optionalStudent = studentRepository.findById(id);
        return optionalStudent.orElse(null);
    }


    // ============================================================
    // 6. CREATE — Yangi student qo'shish
    // POST /student
    // ============================================================
    @PostMapping
    public String addStudent(@RequestBody StudentDto studentDto) {

        // Guruhni tekshiramiz
        Optional<Group> optionalGroup = groupRepository.findById(studentDto.getGroupId());
        if (!optionalGroup.isPresent()) {
            return "Group not found";
        }

        // Subjectlarni olamiz
        List<Subject> subjects = subjectRepository.findAllById(studentDto.getSubjectIds());

        // Yangi address yaratamiz
        Address address = new Address();
        address.setCity(studentDto.getCity());
        address.setDistrict(studentDto.getDistrict());
        address.setStreet(studentDto.getStreet());
        Address savedAddress = addressRepository.save(address);

        // Yangi student yaratamiz
        Student student = new Student();
        student.setFirstName(studentDto.getFirstName());
        student.setLastName(studentDto.getLastName());
        student.setAddress(savedAddress);
        student.setGroup(optionalGroup.get());
        student.setSubjects(subjects);

        studentRepository.save(student);
        return "Student added";
    }


    // ============================================================
    // 7. UPDATE — Studentni tahrirlash
    // PUT /student/{id}
    // ============================================================
    @PutMapping("/{id}")
    public String editStudent(@PathVariable Integer id, @RequestBody StudentDto studentDto) {

        Optional<Student> optionalStudent = studentRepository.findById(id);
        if (!optionalStudent.isPresent()) {
            return "Student not found";
        }

        Optional<Group> optionalGroup = groupRepository.findById(studentDto.getGroupId());
        if (!optionalGroup.isPresent()) {
            return "Group not found";
        }

        List<Subject> subjects = subjectRepository.findAllById(studentDto.getSubjectIds());

        Student student = optionalStudent.get();
        student.setFirstName(studentDto.getFirstName());
        student.setLastName(studentDto.getLastName());
        student.setGroup(optionalGroup.get());
        student.setSubjects(subjects);

        // Mavjud addressini yangilaymiz
        Address address = student.getAddress();
        address.setCity(studentDto.getCity());
        address.setDistrict(studentDto.getDistrict());
        address.setStreet(studentDto.getStreet());
        addressRepository.save(address);

        studentRepository.save(student);
        return "Student edited";
    }


    // ============================================================
    // 8. DELETE — Studentni o'chirish
    // DELETE /student/{id}
    // ============================================================
    @DeleteMapping("/{id}")
    public String deleteStudent(@PathVariable Integer id) {
        try {
            studentRepository.deleteById(id);
            return "Student deleted";
        } catch (Exception e) {
            return "Error in deleting";
        }
    }
}