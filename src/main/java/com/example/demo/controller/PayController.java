package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.dto.PayDTO;
import com.example.demo.po.Pay;
import com.example.demo.service.PayService;
import com.example.demo.vo.PayVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pay")
public class PayController {

    @Autowired
    private PayService payService;

    @PostMapping
    public PayVO create(@RequestBody PayDTO payDTO) {
        Pay pay = new Pay();
        BeanUtils.copyProperties(payDTO, pay);
        payService.save(pay);
        PayVO payVO = new PayVO();
        BeanUtils.copyProperties(pay, payVO);
        return payVO;
    }

    @PutMapping("/{id}")
    public PayVO update(@PathVariable Integer id, @RequestBody PayDTO payDTO) {
        Pay pay = payService.getById(id);
        if (pay == null) {
            throw new RuntimeException("支付记录不存在");
        }
        BeanUtils.copyProperties(payDTO, pay);
        payService.updateById(pay);
        PayVO payVO = new PayVO();
        BeanUtils.copyProperties(pay, payVO);
        return payVO;
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Integer id) {
        return payService.removeById(id);
    }

    @GetMapping("/{id}")
    public PayVO get(@PathVariable Integer id) {
        Pay pay = payService.getById(id);
        PayVO payVO = new PayVO();
        BeanUtils.copyProperties(pay, payVO);
        return payVO;
    }

    @GetMapping("/list")
    public List<PayVO> list() {
        List<Pay> payList = payService.list();
        return payList.stream().map(pay -> {
            PayVO payVO = new PayVO();
            BeanUtils.copyProperties(pay, payVO);
            return payVO;
        }).collect(Collectors.toList());
    }

    @GetMapping("/page")
    public Page<PayVO> page(@RequestParam(defaultValue = "1") int current,
                            @RequestParam(defaultValue = "10") int size,
                            @RequestParam(required = false) String payNo,
                            @RequestParam(required = false) String orderNo) {
        QueryWrapper<Pay> queryWrapper = new QueryWrapper<>();
        if (payNo != null) {
            queryWrapper.like("pay_no", payNo);
        }
        if (orderNo != null) {
            queryWrapper.like("order_no", orderNo);
        }
        Page<Pay> page = payService.page(new Page<>(current, size), queryWrapper);
        Page<PayVO> payVOPage = new Page<>();
        BeanUtils.copyProperties(page, payVOPage, "records");
        payVOPage.setRecords(page.getRecords().stream().map(pay -> {
            PayVO payVO = new PayVO();
            BeanUtils.copyProperties(pay, payVO);
            return payVO;
        }).collect(Collectors.toList()));
        return payVOPage;
    }
}