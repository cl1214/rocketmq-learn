package com.cl;

import com.alibaba.fastjson2.util.DateUtils;
import com.cl.constant.Mqconstant;
import com.cl.damio.Account;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.*;
import org.apache.rocketmq.client.exception.MQBrokerException;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.MessageQueueSelector;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.Pair;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.common.message.MessageQueue;
import org.apache.rocketmq.remoting.exception.RemotingException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@SpringBootTest(classes = App.class)
public class SyncMessageTest {

    @Test
    public void produce() throws Exception {

        List<Account> list = new ArrayList<>();
        list.add(new Account(1, "存钱"));
        list.add(new Account(2, "存钱"));
        list.add(new Account(1, "取钱"));
        list.add(new Account(2, "取钱"));

        list.add(new Account(1, "发财"));
        list.add(new Account(2, "发财"));
        DefaultMQProducer producer = new DefaultMQProducer("sync-producer-group");
        producer.setNamesrvAddr(Mqconstant.NAMESRV_ADDR);
        producer.start();

        list.forEach(e -> {
            Message message = new Message("syncTopic", e.toString().getBytes());
            SendResult send = null;
            try {
                send = producer.send(message, new MessageQueueSelector() {
                    @Override
                    public MessageQueue select(List<MessageQueue> list, Message message, Object o) {
                        int id = Integer.valueOf(o.toString());
                        return list.get(id % list.size());
                    }
                }, e.getUserId());
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            System.out.println(send.getSendStatus());
        });

        producer.shutdown();


    }

    @Test
    public void consumer() throws Exception {
        DefaultMQPushConsumer consumer = new DefaultMQPushConsumer("sync-consumer-group");
        consumer.setNamesrvAddr(Mqconstant.NAMESRV_ADDR);

        consumer.subscribe("syncTopic", "*");
        consumer.registerMessageListener(new MessageListenerOrderly() {
            @Override
            public ConsumeOrderlyStatus consumeMessage(List<MessageExt> list, ConsumeOrderlyContext consumeOrderlyContext) {

                System.out.println(new String(list.get(0).getBody()));
                System.out.println("线程id：" + Thread.currentThread().getId());
                return ConsumeOrderlyStatus.SUCCESS;
            }
        });
        consumer.start();

        System.in.read();

    }
}
