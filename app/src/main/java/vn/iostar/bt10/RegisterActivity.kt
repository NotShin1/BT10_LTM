package vn.iostar.bt10

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {
    lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register) // Bạn tự tạo layout gồm 2 Edittext và 1 Button nhé

        dbHelper = DatabaseHelper(this)

        val edtUser = findViewById<EditText>(R.id.edtRegUser)
        val edtPass = findViewById<EditText>(R.id.edtRegPass)
        val btnReg = findViewById<Button>(R.id.btnRegSubmit)

        btnReg.setOnClickListener {
            val user = edtUser.text.toString()
            val pass = edtPass.text.toString()

            if(user.isNotEmpty() && pass.isNotEmpty()){
                val res = dbHelper.registerUser(user, pass)
                if(res > 0){
                    // Tự động tạo dữ liệu mẫu cho bài tập sinh động
                    dbHelper.createDemoData(res.toInt())

                    Toast.makeText(this, "Đăng ký thành công! Đã thêm dữ liệu mẫu.", Toast.LENGTH_SHORT).show()
                    finish() // Quay lại màn hình Login
                } else {
                    Toast.makeText(this, "Lỗi đăng ký", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}