package com.sky.controller.user;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sky.constant.StatusConstant;
import com.sky.dto.BlindBoxDrawDTO;
import com.sky.entity.BlindBox;
import com.sky.result.Result;
import com.sky.service.BlindBoxService;
import com.sky.vo.BlindBoxDrawResultVO;
import com.sky.vo.BlindBoxVO;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/user/blindBox")
@Slf4j
public class BlindBoxController {

    @Autowired
    private BlindBoxService blindBoxService;

    @GetMapping("/list")
    public Result<List<BlindBox>> list() {
        log.info("获取盲盒活动列表");
        BlindBox blindBox = BlindBox.builder()
                .status(StatusConstant.ENABLE)
                .build();
        List<BlindBox> list = blindBoxService.list(blindBox);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<BlindBoxVO> getById(@PathVariable Long id) {
        log.info("获取盲盒活动详情：id={}", id);
        BlindBoxVO blindBoxVO = blindBoxService.getById(id);
        return Result.success(blindBoxVO);
    }

    @PostMapping("/draw")
    public Result<BlindBoxDrawResultVO> draw(@RequestBody BlindBoxDrawDTO blindBoxDrawDTO) {
        log.info("抽取盲盒：{}", blindBoxDrawDTO);
        BlindBoxDrawResultVO result = blindBoxService.draw(blindBoxDrawDTO);
        return Result.success(result);
    }
}
