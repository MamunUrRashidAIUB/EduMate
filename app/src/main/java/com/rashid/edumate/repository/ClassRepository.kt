package com.rashid.edumate.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.rashid.edumate.models.ClassModel
import com.rashid.edumate.utils.AuthManager

class ClassRepository {
    
    private val database: DatabaseReference = FirebaseDatabase.getInstance().reference
    private val classesRef: DatabaseReference = database.child("classes")
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    
    // Add a new class
    fun addClass(classModel: ClassModel, callback: (Boolean, String?) -> Unit) {
        try {
            val currentUser = auth.currentUser
            
            if (currentUser != null) {
                val classId = classesRef.push().key
                
                if (classId != null) {
                    val updatedClass = classModel.copy(
                        classId = classId,
                        teacherId = currentUser.uid
                    )
                    
                    classesRef.child(classId).setValue(updatedClass)
                        .addOnSuccessListener {
                            callback(true, null)
                        }
                        .addOnFailureListener { exception ->
                            val errorMsg = "Firebase error: ${exception.message} (Code: ${exception.javaClass.simpleName})"
                            callback(false, errorMsg)
                        }
                } else {
                    callback(false, "Failed to generate class ID")
                }
            } else {
                callback(false, "User not authenticated")
            }
        } catch (e: Exception) {
            callback(false, e.message)
        }
    }
    
    // Get all classes for current user
    fun getUserClasses(callback: (List<ClassModel>) -> Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            classesRef.orderByChild("teacherId").equalTo(currentUser.uid)
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val classes = mutableListOf<ClassModel>()
                        for (classSnapshot in snapshot.children) {
                            val classModel = classSnapshot.getValue(ClassModel::class.java)
                            classModel?.let { classes.add(it) }
                        }
                        callback(classes)
                    }
                    
                    override fun onCancelled(error: DatabaseError) {
                        callback(emptyList())
                    }
                })
        } else {
            callback(emptyList())
        }
    }
    
    fun getUpcomingClasses(callback: (List<ClassModel>) -> Unit) {
        val currentUser = auth.currentUser
        
        if (currentUser != null) {
            classesRef.addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val upcomingClasses = mutableListOf<ClassModel>()
                        
                        for (classSnapshot in snapshot.children) {
                            val classModel = classSnapshot.getValue(ClassModel::class.java)
                            classModel?.let { 
                                if (it.teacherId == currentUser.uid) {
                                    upcomingClasses.add(it)
                                }
                            }
                        }
                        
                        upcomingClasses.sortByDescending { it.createdAt }
                        callback(upcomingClasses)
                    }
                    
                    override fun onCancelled(error: DatabaseError) {
                        callback(emptyList())
                    }
                })
        } else {
            callback(emptyList())
        }
    }
    
    // Update a class
    fun updateClass(classModel: ClassModel, callback: (Boolean, String?) -> Unit) {
        try {
            classesRef.child(classModel.classId).setValue(classModel)
                .addOnSuccessListener {
                    callback(true, null)
                }
                .addOnFailureListener { exception ->
                    callback(false, exception.message)
                }
        } catch (e: Exception) {
            callback(false, e.message)
        }
    }
    
    // Delete a class
    fun deleteClass(classId: String, callback: (Boolean, String?) -> Unit) {
        try {
            classesRef.child(classId).removeValue()
                .addOnSuccessListener {
                    callback(true, null)
                }
                .addOnFailureListener { exception ->
                    callback(false, exception.message)
                }
        } catch (e: Exception) {
            callback(false, e.message)
        }
    }
    
    // Get single class by ID
    fun getClass(classId: String, callback: (ClassModel?) -> Unit) {
        classesRef.child(classId).get()
            .addOnSuccessListener { snapshot ->
                val classModel = snapshot.getValue(ClassModel::class.java)
                callback(classModel)
            }
            .addOnFailureListener {
                callback(null)
            }
    }
}