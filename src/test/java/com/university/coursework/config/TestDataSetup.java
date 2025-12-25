package com.university.coursework.config;

import com.university.coursework.domain.enums.Role;
import com.university.coursework.entity.GradeEntity;
import com.university.coursework.entity.StudentEntity;
import com.university.coursework.entity.SubjectEntity;
import com.university.coursework.entity.UserEntity;
import com.university.coursework.repository.GradeRepository;
import com.university.coursework.repository.StudentRepository;
import com.university.coursework.repository.SubjectRepository;
import com.university.coursework.repository.UserRepository;
import com.university.coursework.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TestDataSetup {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public TestData setupTestData() {
        gradeRepository.deleteAll();
        studentRepository.deleteAll();
        subjectRepository.deleteAll();
        userRepository.deleteAll();

        UserEntity user = userRepository.save(UserEntity.builder()
                .email("test_admin@example.com")
                .password("securepassword")
                .role(Role.ADMIN)
                .build());

        String userToken = jwtTokenProvider.createToken(user.getEmail(), user.getRole());

        StudentEntity student = studentRepository.save(StudentEntity.builder()
                .user(user)
                .fullName("Test Student")
                .studentGroup("PD-34")
                .recordBookNumber("RB-0001")
                .build());

        SubjectEntity subject = subjectRepository.save(SubjectEntity.builder()
                .name("Java Programming")
                .semester(3)
                .credits(5)
                .teacherName("Ivan Ivanov")
                .build());

        GradeEntity grade = gradeRepository.save(GradeEntity.builder()
                .student(student)
                .subject(subject)
                .gradeValue(95)
                .ectsGrade("A")
                .gradedAt(LocalDate.now())
                .comment("Excellent work")
                .build());

        return new TestData(user.getId(), student.getId(), subject.getId(), grade.getId(), userToken);
    }

    public record TestData(UUID userId, UUID studentId, UUID subjectId, UUID gradeId, String userToken) {}
}
