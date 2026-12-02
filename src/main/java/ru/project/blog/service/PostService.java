package ru.project.blog.service;


import org.springframework.web.multipart.MultipartFile;
import ru.project.blog.dto.PostRequestDto;
import ru.project.blog.dto.PostResponseDto;
import ru.project.blog.dto.PostsPageResponseDto;

public interface PostService {

    PostsPageResponseDto getPosts(String search, int pageNumber, int pageSize);

    PostResponseDto getPostById(long id);

    PostResponseDto createPost(PostRequestDto request);

    PostResponseDto updatePost(long id, PostRequestDto request);

    void deletePost(long id);

    int addLike(long id);

    void updatePostImage(long id, MultipartFile image);

    byte[] getPostImage(long id);

    void checkPostExists(long postId);
}
