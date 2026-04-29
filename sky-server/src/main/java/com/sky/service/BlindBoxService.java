package com.sky.service;

import java.util.List;

import com.sky.dto.BlindBoxDrawDTO;
import com.sky.entity.BlindBox;
import com.sky.vo.BlindBoxDrawResultVO;
import com.sky.vo.BlindBoxVO;

public interface BlindBoxService {

    List<BlindBox> list(BlindBox blindBox);

    BlindBoxVO getById(Long id);

    BlindBoxDrawResultVO draw(BlindBoxDrawDTO blindBoxDrawDTO);
}
