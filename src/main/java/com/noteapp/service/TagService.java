package com.noteapp.service;

import java.util.List;

public interface TagService {
    List<String> getTopTags(Long userId);
}
