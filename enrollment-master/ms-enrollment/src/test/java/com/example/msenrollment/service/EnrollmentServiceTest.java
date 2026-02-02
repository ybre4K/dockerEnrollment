package com.example.msenrollment.service;

import com.example.msenrollment.entity.Enrollment;
import com.example.msenrollment.feign.CourseFeign;
import com.example.msenrollment.feign.StudentFeign;
import com.example.msenrollment.modele.Course;
import com.example.msenrollment.modele.Student;
import com.example.msenrollment.repository.EnrollmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Classe de test unitaire pour EnrollmentService
 * - On utilise Mockito pour simuler (mock) les dépendances:
 *   EnrollmentRepository, StudentFeign, CourseFeign
 * - On teste uniquement la logique du service (pas de BD réelle, pas d'appel HTTP réel)
 */
@ExtendWith(MockitoExtension.class) // activer Mockito dans cette classe de test
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository; // Mock de la couche repository (BD)

    @Mock
    private CourseFeign courseFeign; // Mock des appels vers le microservice Course

    @Mock
    private StudentFeign studentFeign; // Mock des appels vers le microservice Student

    @InjectMocks
    private EnrollmentService enrollmentService;
    // Mockito va créer EnrollmentService et injecter automatiquement les mocks dedans.

    // ================= getEnrollments() =================

    /**
     * But:
     * Vérifier que getEnrollments() enrichit chaque Enrollment avec:
     * - le bon Student (en fonction de studentId)
     * - le bon Course (en fonction de courseId)
     */
    @Test
    void getEnrollments_shouldAttachStudentAndCourse_whenIdsMatch() {

        // -------- Arrange (préparation des données + mocks) --------

        // Deux enrollments venant de la BD (sans student/course au départ)
        Enrollment e1 = new Enrollment();
        e1.setStudentId(1L);
        e1.setCourseId(10L);

        Enrollment e2 = new Enrollment();
        e2.setStudentId(2L);
        e2.setCourseId(20L);

        // Quand le service appelle enrollmentRepository.findAll(),
        // on retourne ces 2 enrollments
        when(enrollmentRepository.findAll()).thenReturn(List.of(e1, e2));

        // Liste d'étudiants simulée venant du microservice Student
        Student s1 = new Student(1L, "Ali", "ali@gmail.com");
        Student s2 = new Student(2L, "Sara", "sara@gmail.com");

        // Liste de cours simulée venant du microservice Course
        Course c1 = new Course(10L, "Java", "Backend");
        Course c2 = new Course(20L, "Spring", "Microservices");

        // Quand le service appelle studentFeign.getStudents(),
        // on retourne s1 et s2
        when(studentFeign.getStudents()).thenReturn(List.of(s1, s2));

        // Quand le service appelle courseFeign.getCourses(),
        // on retourne c1 et c2
        when(courseFeign.getCourses()).thenReturn(List.of(c1, c2));

        // -------- Act (exécution de la méthode testée) --------
        List<Enrollment> result = enrollmentService.getEnrollments();

        // -------- Assert (vérifications) --------

        // On attend 2 enrollments
        assertEquals(2, result.size());

        // Vérifie que le 1er enrollment est enrichi avec s1 et c1
        // assertSame = c'est EXACTEMENT le même objet (même référence)
        assertSame(s1, result.get(0).getStudent());
        assertSame(c1, result.get(0).getCourse());

        // Vérifie que le 2ème enrollment est enrichi avec s2 et c2
        assertSame(s2, result.get(1).getStudent());
        assertSame(c2, result.get(1).getCourse());

        // -------- Verify (vérifie les appels) --------
        verify(enrollmentRepository).findAll();
        verify(studentFeign).getStudents();
        verify(courseFeign).getCourses();
    }

    // ================= setEnrollment() =================

    /**
     * But:
     * Vérifier que setEnrollment() sauvegarde l'inscription
     * si Student et Course existent.
     */
    @Test
    void setEnrollment_shouldSave_whenStudentAndCourseExist() {

        // -------- Arrange --------
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(1L);
        enrollment.setCourseId(10L);

        // Student et Course existants (retournés par Feign)
        Student student = new Student(1L, "Youssef", "youssef@gmail.com");
        Course course = new Course(10L, "Java", "Backend");

        // studentFeign.getStudent(1L) retourne un student valide
        when(studentFeign.getStudent(1L)).thenReturn(student);

        // courseFeign.getCourse(10L) retourne un course valide
        when(courseFeign.getCourse(10L)).thenReturn(course);

        // Simule la sauvegarde en BD
        when(enrollmentRepository.save(enrollment)).thenReturn(enrollment);

        Enrollment result = enrollmentService.setEnrollment(enrollment);

        assertNotNull(result);
        assertEquals(1L, result.getStudentId());
        assertEquals(10L, result.getCourseId());

        verify(studentFeign).getStudent(1L);
        verify(courseFeign).getCourse(10L);
        //test avec nombre de methode
        verify(enrollmentRepository).save(enrollment);
    }

    /**
     * But:
     * Vérifier que setEnrollment() lève une exception
     * si Student n'existe pas.
     */
    @Test
    void setEnrollment_shouldThrow_whenStudentNotFound() {

        // -------- Arrange --------
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(1L);
        enrollment.setCourseId(10L);

        // Simule "Student not found" (ex: 404)
        when(studentFeign.getStudent(1L))
                .thenThrow(new RuntimeException("404"));

        // -------- Act + Assert --------
        // assertThrows vérifie qu'une exception RuntimeException est bien levée
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> enrollmentService.setEnrollment(enrollment));

        // Vérifie que le message contient "Student not found"
        // (ce message doit venir de ton EnrollmentService)
        assertTrue(ex.getMessage().contains("Student not found"));

        // -------- Verify --------
        verify(studentFeign).getStudent(1L);

        // Puisqu'on a échoué dès le student, on ne doit PAS appeler courseFeign
        verifyNoInteractions(courseFeign);

        // Et on ne doit PAS sauvegarder en BD
        verify(enrollmentRepository, never()).save(any());
        // never() = 0 appel attendu
    }

    /**
     * But:
     * Vérifier que setEnrollment() lève une exception
     * si Course n'existe pas (Student existe).
     */
    @Test
    void setEnrollment_shouldThrow_whenCourseNotFound() {

        // -------- Arrange --------
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(1L);
        enrollment.setCourseId(10L);

        // Student existe
        Student student = new Student(1L, "Youssef", "youssef@gmail.com");

        when(studentFeign.getStudent(1L)).thenReturn(student);

        // Course not found (ex: 404)
        when(courseFeign.getCourse(10L))
                .thenThrow(new RuntimeException("404"));

        // -------- Act + Assert --------
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> enrollmentService.setEnrollment(enrollment));

        // Message d'erreur attendu (doit être géré par ton service)
        assertTrue(ex.getMessage().contains("Course not found"));

        // -------- Verify --------
        verify(studentFeign).getStudent(1L);
        verify(courseFeign).getCourse(10L);

        // Si course n'existe pas => pas de sauvegarde
        verify(enrollmentRepository, never()).save(any());
    }
}
