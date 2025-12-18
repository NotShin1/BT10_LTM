package vn.iostar.bt10

import android.app.Dialog
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    lateinit var dbHelper: DatabaseHelper
    lateinit var recyclerView: RecyclerView
    lateinit var adapter: TaskAdapter
    lateinit var btnAdd: FloatingActionButton
    var currentUserId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Layout: RecyclerView và FloatingActionButton

        dbHelper = DatabaseHelper(this)

        // Lấy UserID từ Login gửi sang
        currentUserId = intent.getIntExtra("USER_ID", -1)

        recyclerView = findViewById(R.id.recyclerView)
        btnAdd = findViewById(R.id.fabAdd)

        recyclerView.layoutManager = LinearLayoutManager(this)

        // Khởi tạo Adapter và xử lý sự kiện click Sửa/Xóa
        adapter = TaskAdapter(arrayListOf(),
            onEditClick = { task -> showDialog(task) },
            onDeleteClick = { task ->
                dbHelper.deleteTask(task.id)
                loadData()
                Toast.makeText(this, "Đã xóa!", Toast.LENGTH_SHORT).show()
            }
        )
        recyclerView.adapter = adapter

        // Load dữ liệu lần đầu
        loadData()

        btnAdd.setOnClickListener {
            showDialog(null) // null nghĩa là thêm mới
        }
    }

    private fun loadData() {
        if (currentUserId != -1) {
            val list = dbHelper.getAllTasks(currentUserId)
            adapter.updateList(list)
        }
    }

    // Dialog dùng chung cho cả Thêm và Sửa
    private fun showDialog(task: Task?) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_task) // Layout dialog gồm 2 EditText và 1 Button Save
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        val edtTitle = dialog.findViewById<EditText>(R.id.edtDialogTitle)
        val edtDesc = dialog.findViewById<EditText>(R.id.edtDialogDesc)
        val btnSave = dialog.findViewById<Button>(R.id.btnDialogSave)

        // Nếu là sửa, điền dữ liệu cũ vào
        task?.let {
            edtTitle.setText(it.title)
            edtDesc.setText(it.description)
        }

        btnSave.setOnClickListener {
            val title = edtTitle.text.toString()
            val desc = edtDesc.text.toString()

            if (title.isNotEmpty()) {
                if (task == null) {
                    // Thêm mới
                    dbHelper.addTask(title, desc, currentUserId)
                    Toast.makeText(this, "Đã thêm!", Toast.LENGTH_SHORT).show()
                } else {
                    // Cập nhật
                    val newTask = Task(task.id, title, desc, currentUserId)
                    dbHelper.updateTask(newTask)
                    Toast.makeText(this, "Đã sửa!", Toast.LENGTH_SHORT).show()
                }
                loadData()
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Tiêu đề không được trống", Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show()
    }
}