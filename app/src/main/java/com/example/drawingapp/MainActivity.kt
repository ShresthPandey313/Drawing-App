package com.example.drawingapp

import android.Manifest
import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.Menu
import android.view.MenuItem
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import yuku.ambilwarna.AmbilWarnaDialog
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var undoButton: ImageButton
    private lateinit var colorWheel: ImageButton
    private lateinit var constrainLayout2: ConstraintLayout
    private lateinit var blueButton: ImageButton
    private lateinit var greenButton: ImageButton
    private lateinit var redButton: ImageButton
    private lateinit var blackButton: ImageButton
    private lateinit var orangeButton: ImageButton
    private lateinit var drawingView: DrawingView
    private lateinit var painBrushButton: ImageButton
   private lateinit var galleryButton: ImageButton
   private lateinit var saveButton: ImageButton
   private var BrushDialogue: Dialog? = null
    private var showWheelColorDialog: AmbilWarnaDialog? = null

   val openGalleryLauncher: ActivityResultLauncher<Intent> =
       registerForActivityResult(ActivityResultContracts.StartActivityForResult()){ result ->
           findViewById<ImageView>(R.id.gallery_image).setImageURI(result.data?.data)
       }

   val requestPermission: ActivityResultLauncher<Array<String>> =
       registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
           permissions.entries.forEach {
               val isGranted = it.value
               val permissionName = it.key
               if (isGranted && permissionName == Manifest.permission.READ_MEDIA_IMAGES) {
                   Toast.makeText(this, "permission is granted", Toast.LENGTH_SHORT).show()
                   val pickIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                   openGalleryLauncher.launch(pickIntent)
               }else{
                   if(permissionName == Manifest.permission.READ_MEDIA_IMAGES){
                       Toast.makeText(this, "$permissionName is denied", Toast.LENGTH_SHORT).show()
                   }
               }

           }
       }

    val saveImagePermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()){ granted ->
            if(granted){
                Toast.makeText(this, "permission is granted", Toast.LENGTH_SHORT).show()
                CoroutineScope(IO).launch {
                    saveImage(getBitmapFromView(findViewById<ConstraintLayout>(R.id.constrain_l3)))
                }
            }else{

                    Toast.makeText(this, "permission is denied", Toast.LENGTH_SHORT).show()

            }
        }
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<MaterialToolbar>(R.id.materialToolbar)
        setSupportActionBar(toolbar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        drawingView = findViewById(R.id.DrawingView)
        colorWheel = findViewById(R.id.color_wheel_button)
        constrainLayout2 = findViewById(R.id.constrain_l2)
        blueButton = findViewById(R.id.blue_button)
        greenButton = findViewById(R.id.green_button)
        redButton = findViewById(R.id.red_button)
        blackButton = findViewById(R.id.black_button)
        orangeButton = findViewById(R.id.orange_button)
        painBrushButton = findViewById(R.id.paint_brush_button)
        undoButton = findViewById(R.id.undo_button)
        galleryButton = findViewById(R.id.gallery_button)
        saveButton = findViewById(R.id.save_button)



//        requestPermission.launch(arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE))

//        galleryButton.setOnClickListener {
//            val builder = AlertDialog.Builder(this)
//            builder.setTitle("storage permission")
//                .setMessage("you have to click on yes")
//                .setPositiveButton("yes") {dialog, _ ->
//                    constrainLayout2.visibility =View.VISIBLE
//                    dialog.dismiss()
//                }.setNegativeButton("no") {dialog, _ ->
//                    Toast.makeText(this, "you click no ", Toast.LENGTH_SHORT).show()
//                    constrainLayout2.visibility = View.INVISIBLE
//                }
//            builder.create().show()
//
//        }



        blueButton.setOnClickListener(this)
        greenButton.setOnClickListener(this)
        redButton.setOnClickListener(this)
        blackButton.setOnClickListener(this)
        orangeButton.setOnClickListener(this)
        undoButton.setOnClickListener(this)
        colorWheel.setOnClickListener(this)
        galleryButton.setOnClickListener(this)
        saveButton.setOnClickListener(this)
        painBrushButton.setOnClickListener(this)


    }

    private fun initBrushDialog(){
        if (BrushDialogue == null){
            BrushDialogue = Dialog(this)
            BrushDialogue?.setContentView(R.layout.dialogue_brush)
        }

        val seekBarProgress = BrushDialogue?.findViewById<SeekBar>(R.id.seekbar_id)
        var seekBarText = BrushDialogue?.findViewById<TextView>(R.id.seekbar_progress_id)

        seekBarProgress?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar,
                progress: Int,
                fromUser: Boolean
            ) {
                drawingView.changeBrushSize(seekBar.progress.toFloat())
                seekBarText?.text = seekBar.progress.toString()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}

        })
    }

    private fun showBrushChangeDialogue() {
        initBrushDialog()
        BrushDialogue?.show()
    }


    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.blue_button -> drawingView.changeColor(Color.BLUE)
            R.id.green_button -> drawingView.changeColor(Color.GREEN)
            R.id.red_button -> drawingView.changeColor(Color.RED)
            R.id.black_button -> drawingView.changeColor(Color.BLACK)
            R.id.orange_button -> drawingView.changeColor(Color.parseColor("#EFB041"))
            R.id.undo_button -> drawingView.undoPath()
            R.id.paint_brush_button -> showBrushChangeDialogue()
            R.id.color_wheel_button -> {
                showColorWheel()
            }
            R.id.save_button -> {

                    val layout = findViewById<ConstraintLayout>(R.id.constrain_l3)
                    val bitmap = getBitmapFromView(layout)
                    CoroutineScope(IO).launch {
                        saveImage(bitmap)
                    }
            }
            R.id.gallery_button -> {

                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED
                ){
                    requestStoragePermission()
                }else{

                    val pickIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                    openGalleryLauncher.launch(pickIntent)
                }

            }

        }
    }

    // this function is created to access the color wheel provided by the git user
    private fun showColorWheel(){
        if(showWheelColorDialog == null){
            showWheelColorDialog= AmbilWarnaDialog(this,Color.GREEN, object: AmbilWarnaDialog.OnAmbilWarnaListener{
                override fun onCancel(dialog: AmbilWarnaDialog?) {
                }
                override fun onOk(dialog: AmbilWarnaDialog?, color: Int) {
                    drawingView.changeColor(color)
                }

            })
        }

        showWheelColorDialog?.show()
    }
       // This function is created and it is use to check  if the user has given the permission of the
     //    of the storage or not when clicked on the gallery button .
       //    1 ... if the user opened the app for the first time then the
    //                       storage permission dialogue opened if clicked on the gallery ..
    //       2....  when user click on the gallery button this function came in the process if image storage permission is
    //              denied the showRationlDialog() function came in the process
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun requestStoragePermission(){

            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.READ_MEDIA_IMAGES)){
                showRationalDialog()
            }else{
                requestPermission.launch(
                    arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
                )
            }

    }

    // This function is created to show the pop-Up dialogue if the user is denied the permission of
    //     the image. the pop-up appear (Alert Dialog)
    //     this function is called in the requestStoragePermission()
    private fun showRationalDialog(){
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Storage Permission")
            .setMessage("you have to turn on the storage permission to access the gallery")
            .setPositiveButton("yes") {dialog, _ ->
                dialog.dismiss()
                requestPermission.launch(
                    arrayOf(Manifest.permission.READ_MEDIA_IMAGES))
            }.setNegativeButton("no") {dialog, _ ->
                dialog.dismiss()
            }
        builder.create().show()

    }

    private fun getBitmapFromView(view: View): Bitmap{
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        view.draw(canvas)
        return bitmap
    }

    private suspend fun saveImage(bitmap: Bitmap) {
        val filename = "image-${System.currentTimeMillis()}.jpg"

        val fos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ (API 29+) → Scoped storage
            val contentValues = android.content.ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/DrawingApp")
            }
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            contentResolver.openOutputStream(uri!!)
        } else {
            // Android 9 and below → need WRITE_EXTERNAL_STORAGE
            val root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).toString()
            val file = File(root, filename)
            FileOutputStream(file)
        }

        fos?.use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)
        }

        withContext(Main) {
            Toast.makeText(this@MainActivity, "$filename saved to gallery!", Toast.LENGTH_SHORT).show()
        }
    }



    // this is the code of the action bar where the app name is mention and there is total reset button
    //          this whole two function is overriden to make the total reset button in action

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu,menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item?.itemId) {
            R.id.reset_icon_id -> {
                drawingView.totalReset()
                return true
            }

            else -> {
                return super.onOptionsItemSelected(item)
            }

        }

    }

}