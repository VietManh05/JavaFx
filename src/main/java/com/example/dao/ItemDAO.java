package com.example.dao;

import com.example.entity.Item;
import com.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class ItemDAO {
    
    /**
     * Get all items from database
     */
    public List<Item> getAllItems() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query<Item> query = session.createQuery("FROM Item", Item.class);
            return query.list();
        } finally {
            session.close();
        }
    }
    
    /**
     * Get item by id
     */
    public Item getItemById(Integer id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.get(Item.class, id);
        } finally {
            session.close();
        }
    }
    
    /**
     * Save new item
     */
    public void saveItem(Item item) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            session.save(item);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
    
    /**
     * Update existing item
     */
    public void updateItem(Item item) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            session.merge(item);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
    
    /**
     * Delete item
     */
    public void deleteItem(Integer id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Item item = session.get(Item.class, id);
            if (item != null) {
                session.delete(item);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
}
