package com.cl;

import com.alibaba.fastjson2.util.DateUtils;
import com.cl.constant.Mqconstant;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyContext;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.common.message.MessageExt;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;
import java.util.List;

@SpringBootTest(classes = App.class)
public class DelayMessageTest {

    @Test
    public void produce() throws Exception {
        DefaultMQProducer producer = new DefaultMQProducer("delay-producer-group");
        producer.setNamesrvAddr(Mqconstant.NAMESRV_ADDR);
        producer.start();
        long time = System.currentTimeMillis();
        time = time + 10 * 1000;
        System.out.println("发送时间" + DateUtils.formatYMDHMS19(new Date()));
        Message message = new Message("delayTopic", "我爱学习".getBytes());
        message.setDeliverTimeMs(time);
        SendResult send = producer.send(message);
        System.out.println(send.getSendStatus());

        producer.shutdown();

    }

    @Test
    public void consumer() throws Exception {
        DefaultMQPushConsumer consumer = new DefaultMQPushConsumer("delay-consumer-group");
        consumer.setNamesrvAddr(Mqconstant.NAMESRV_ADDR);

        consumer.subscribe("delayTopic", "*");
        consumer.registerMessageListener(new MessageListenerConcurrently() {
            @Override
            public ConsumeConcurrentlyStatus consumeMessage(List<MessageExt> list, ConsumeConcurrentlyContext consumeConcurrentlyContext) {
                System.out.println(new String(list.get(0).getBody()));
                System.out.println("消费时间" + DateUtils.formatYMDHMS19(new Date()));
                return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
            }
        });
        consumer.start();

        System.in.read();

    }
}
