package ru.project.myBloc.service;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.project.myBloc.repository.CommentRepository;
import ru.project.myBloc.repository.PostRepository;

@SpringBootTest
public abstract class ServiceBaseTest {

    @MockitoBean
    protected PostRepository postRepository;

    @MockitoBean
    protected CommentRepository commentRepository;
}
