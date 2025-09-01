package com.boot;

import com.cl.App;
import com.cl.damio.Account;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest(classes = App.class)
public class MessageSendTest {


    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Test
    public void produce() throws Exception {
        // boot普通消息
        rocketMQTemplate.syncSend("bootcommonTopic", "boot普通消息");

        // boot异步消息
        rocketMQTemplate.asyncSend("bootCommonAsyncTopic", "boot异步消息", new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                System.out.println("boot同步消息发送成功");
            }

            @Override
            public void onException(Throwable throwable) {

            }
        });

        // boot单向消息消息
        rocketMQTemplate.sendOneWay("bootOneWayTopic", "boot单向消息");

        // 顺序消息
        List<Account> list = new ArrayList<>();
        list.add(new Account(1, "存钱"));
        list.add(new Account(2, "存钱"));
        list.add(new Account(1, "取钱"));
        list.add(new Account(2, "取钱"));
        list.add(new Account(1, "发财"));
        list.add(new Account(2, "发财"));
        list.forEach(e -> {
            rocketMQTemplate.syncSendOrderly("bootOrderlyTopic", e.toString(), e.getUserId().toString());
        });

        // tag消息
        rocketMQTemplate.syncSend("bootTagTopic:A", "boot tag消息 A");
        rocketMQTemplate.sendOneWay("bootTagTopic:B", "boot tag消息 B");

        // key消息
        Message<String> message = MessageBuilder.withPayload("key标识消息").setHeader(RocketMQHeaders.KEYS, "uuid-111").build();
        rocketMQTemplate.syncSend("bootKeyTopic", message);

        // 定时消息
        Message<String> messageDelay = MessageBuilder.withPayload("定时消息").build();
        rocketMQTemplate.syncSend("bootDelayTopic", messageDelay, 1000, 2);
    }
}
