from flask import Flask, request, jsonify
from flask_cors import CORS
import pymysql

app = Flask(__name__)
CORS(app) 

def get_db_connection():
    return pymysql.connect(
        host='localhost',
        user='root',      
        password='admin',       
        database='sistema_biblioteca',
        cursorclass=pymysql.cursors.DictCursor
    )

@app.route('/api/libros', methods=['GET'])
def get_libros():
    try:
        connection = get_db_connection()
        with connection.cursor() as cursor:
            cursor.execute("SELECT * FROM libros")
            libros = cursor.fetchall()
        connection.close()
        return jsonify(libros), 200
    except Exception as e:
        return jsonify({"error": "Error interno del servidor", "details": str(e)}), 500

@app.route('/api/libros', methods=['POST'])
def add_libro():
    data = request.json
    if not data or 'titulo' not in data or 'autor' not in data or 'anio_publicacion' not in data:
        return jsonify({"error": "Faltan campos obligatorios"}), 400
    
    try:
        connection = get_db_connection()
        with connection.cursor() as cursor:
            sql = "INSERT INTO libros (titulo, autor, editorial, anio_publicacion, disponible) VALUES (%s, %s, %s, %s, %s)"
            cursor.execute(sql, (data['titulo'], data['autor'], data.get('editorial', ''), data['anio_publicacion'], data.get('disponible', True)))
            connection.commit()
            nuevo_id = cursor.lastrowid
        connection.close()
        return jsonify({"message": "Libro agregado con éxito", "id": nuevo_id}), 201
    except Exception as e:
        return jsonify({"error": "Error al insertar datos"}), 500

@app.route('/api/libros/<int:id>', methods=['PUT'])
def update_libro(id):
    data = request.json
    try:
        connection = get_db_connection()
        with connection.cursor() as cursor:
            sql = "UPDATE libros SET titulo=%s, autor=%s, editorial=%s, anio_publicacion=%s, disponible=%s WHERE id=%s"
            cursor.execute(sql, (data['titulo'], data['autor'], data.get('editorial', ''), data['anio_publicacion'], data.get('disponible', True), id))
            connection.commit()
            rows_affected = cursor.rowcount
        connection.close()
        
        if rows_affected == 0:
            return jsonify({"error": "Libro no encontrado"}), 404
        return jsonify({"message": "Libro actualizado con éxito"}), 200
    except Exception as e:
        return jsonify({"error": "Error al actualizar datos"}), 500

@app.route('/api/libros/<int:id>', methods=['DELETE'])
def delete_libro(id):
    try:
        connection = get_db_connection()
        with connection.cursor() as cursor:
            sql = "DELETE FROM libros WHERE id=%s"
            cursor.execute(sql, (id,))
            connection.commit()
            rows_affected = cursor.rowcount
        connection.close()
        
        if rows_affected == 0:
            return jsonify({"error": "Libro no encontrado"}), 404
        return jsonify({"message": "Libro eliminado con éxito"}), 200
    except Exception as e:
        return jsonify({"error": "Error al eliminar el registro"}), 500

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)